import java.io.IOException;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;
import java.util.function.BiFunction;

import auth.SessionContext;
import controllers.AuthController;
import controllers.AuthResult;
import controllers.PackageController;
import controllers.QueryResult;
import fileControl.CreateFile;
import fileControl.DeleteFile;
import i18n.Messages;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import models.Package;
import models.Users;
import services.UsersService;


public class PackageManagerApp extends Application {
    private final VBox content = new VBox(12);
    private final AuthController auth = new AuthController(
        SessionContext.getInstance(), database.Connection::connect, Messages.context());
    private final PackageController packages = new PackageController(
        SessionContext.getInstance(), database.Connection::connect, Messages.context());
    private boolean databaseReady;

    @Override
    public void start(Stage stage) {
        databaseReady = auth.prepareDatabase();

        Messages.setLocale(localeOf(languageDialog().showAndWait().orElse("English")));

        content.setPadding(new Insets(20));
        stage.setTitle(Messages.get("app.title"));
        stage.setScene(new Scene(content, 360, 640));
        showAccount(stage);
        stage.show();
    }

    private static Locale localeOf(String label) {
        return switch (label) {
            case "Suomi" -> Locale.forLanguageTag("fi");
            case "عربي" -> Locale.forLanguageTag("ar");
            case "日本語" -> Locale.forLanguageTag("ja");
            default -> Locale.ENGLISH;
        };
    }

    private static ChoiceDialog<String> languageDialog() {
        ChoiceDialog<String> dialog = new ChoiceDialog<>("English", "English", "Suomi", "عربي", "日本語");
        dialog.setTitle(Messages.get("settings.language"));
        dialog.setHeaderText(Messages.get("language.select"));
        dialog.setContentText(Messages.get("settings.current"));
        return dialog;
    }

    private void showAccount(Stage stage) {
        Label result = new Label();
        result.setWrapText(true);

        content.getChildren().setAll(
            new Label(Messages.get("auth.heading")),
            button(Messages.get("auth.login"), () -> showCredentials(stage, false)),
            button(Messages.get("auth.register"), () -> showCredentials(stage, true)),
            button(Messages.get("auth.guest"), () -> showHome(stage)),
            result);
    }

    private void showCredentials(Stage stage, boolean isRegistration) {
        TextField username = field(Messages.get("auth.username"));
        TextField email = field(Messages.get("auth.email"));
        PasswordField password = new PasswordField();
        password.setPromptText(Messages.get("auth.password"));

        Label result = new Label();
        result.setWrapText(true);

        String action = isRegistration ? Messages.get("auth.register") : Messages.get("auth.login");

        content.getChildren().setAll(new Label(action), username);
        if (isRegistration) {
            content.getChildren().add(email);
        }
        content.getChildren().addAll(
            password,
            defaultButton(action, () -> submitCredentials(stage, isRegistration,
                username.getText(), email.getText(), password.getText(), result)),
            result,
            button(Messages.get("tools.back"), () -> showAccount(stage)));
    }

    private void submitCredentials(Stage stage, boolean isRegistration,
                                   String username, String email, String password, Label result) {
        if (username.isBlank() || password.isBlank()
            || (isRegistration && email.isBlank())) {
            result.setText(Messages.get("error.blankField"));
            return;
        }

        AuthResult outcome = isRegistration
            ? auth.register(username.trim(), email.trim(), password)
            : auth.login(username.trim(), password);

        if (outcome.success()) {
            showHome(stage);
        } else {
            result.setText(outcome.message());
        }
    }

    private void showLogout(Stage stage) {
        auth.logout();
        showAccount(stage);
    }


    private void showHome(Stage stage) {
        content.getChildren().setAll(
            new Label(Messages.get("app.title")),
            button(Messages.get("menu.status"), () -> showStatus(stage)),
            button(Messages.get("menu.tools"), () -> showTools(stage)),
            button(Messages.get("menu.settings"), () -> showSettings(stage)),
            button(Messages.get("menu.quit"), stage::close));
    }

    private void showStatus(Stage stage) {
        databaseReady = databaseOnline();
        content.getChildren().setAll(
            new Label(Messages.get("status.heading")),
            new Label(Messages.get("status.database") + " "
                + Messages.get(databaseReady ? "status.online" : "status.notReady")),
            button(Messages.get("tools.back"), () -> showHome(stage)));
    }

    private void showSettings(Stage stage) {
        Label result = new Label();
        result.setWrapText(true);

        content.getChildren().setAll(
            new Label(Messages.get("settings.heading")),
            new Label(auth.isGuest()
                ? Messages.get("auth.guestMode")
                : Messages.get("auth.signedInAs") + " " + auth.currentUsername()),
            button(Messages.get("settings.language"), () -> changeLanguage(stage)),
            button(auth.isGuest() ? Messages.get("auth.login") : Messages.get("auth.logout"),
                () -> showLogout(stage)),
            button(Messages.get("settings.runTests"), () -> result.setText(runTests())),
            result,
            button(Messages.get("tools.back"), () -> showHome(stage)));
    }

    private void changeLanguage(Stage stage) {
        languageDialog().showAndWait().ifPresent(selected -> {
            Messages.setLocale(localeOf(selected));
            auth.rememberLanguage(Messages.getLocale().getLanguage());
            stage.setTitle(Messages.get("app.title"));
            showSettings(stage);
        });
    }

    private String runTests() {
        try {
            new ProcessBuilder("bash", "-c", "mvn test").inheritIO().start();
            return Messages.get("tools.updating");
        } catch (IOException e) {
            return e.getMessage();
        }
    }

    private void showTools(Stage stage) {
        Label result = new Label();
        result.setWrapText(true);

        content.getChildren().setAll(
            new Label(Messages.get("tools.heading")),

            new Label(Messages.get("tools.groupPackages")),
            button(Messages.get("tools.browsePackages"), () -> showPackages(stage)),
            writeButton(Messages.get("tools.addPackage"), () -> showAddPackage(stage)),
            writeButton(Messages.get("tools.removePackage"), () -> showRemovePackage(stage)),
            writeButton(Messages.get("tools.addRepository"), () -> showAddRepository(stage)),

            new Label(Messages.get("tools.groupFiles")),
            button(Messages.get("tools.add"), () -> showFileCreation(stage)),
            button(Messages.get("tools.remove"), () -> showFileDeletion(stage)),

            new Label(Messages.get("tools.groupOther")),
            button(Messages.get("tools.query"), () -> queryUsers(result)),
            button(Messages.get("tools.update"), () -> result.setText(Messages.get("tools.updating"))),
            button(Messages.get("tools.help"), () -> showHelp(stage)),

            result,
            button(Messages.get("tools.back"), () -> showHome(stage)));

        if (!packages.canWrite()) {
            content.getChildren().add(1, new Label(Messages.get("auth.guestMode")));
        }
    }

    private Button writeButton(String title, Runnable action) {
        Button button = button(title, action);
        if (!packages.canWrite()) {
            button.setDisable(true);
        }
        return button;
    }

    private void showHelp(Stage stage) {
        VBox lines = new VBox(12);
        for (String key : new String[] {"help.repository", "help.package", "help.ids", "help.guest"}) {
            Label line = new Label(Messages.get(key));
            line.setWrapText(true);
            lines.getChildren().add(line);
        }

        ScrollPane body = new ScrollPane(lines);
        body.setFitToWidth(true);
        body.setPrefHeight(420);

        content.getChildren().setAll(
            new Label(Messages.get("help.heading")), body,
            button(Messages.get("tools.back"), () -> showTools(stage)));
    }

    private void showPackages(Stage stage) {
        VBox rows = new VBox(12);
        QueryResult<Package> result = packages.listPackages();
        List<Package> items = result.items();
        if (!result.success()) {
            rows.getChildren().add(new Label(result.message()));
        } else if (items.isEmpty()) {
            rows.getChildren().add(new Label(Messages.get("package.none")));
        }
        for (Package item : items) {
            Label row = new Label(item.getId() + " - " + item.getName() + "\n" + item.getDescription());
            row.setWrapText(true);
            rows.getChildren().add(row);
        }
        ScrollPane list = new ScrollPane(rows);
        list.setFitToWidth(true);
        list.setPrefHeight(220);
        content.getChildren().setAll(
            new Label(Messages.get("tools.browsePackages")), list,
            writeButton(Messages.get("tools.translatePackage"), () -> showPackageTranslation(stage)),
            button(Messages.get("tools.back"), () -> showTools(stage)));
    }

    private void showPackageTranslation(Stage stage) {
        TextField id = field(Messages.get("package.id"));
        TextField name = field(Messages.get("package.name"));
        TextField description = field(Messages.get("package.description"));
        Label result = new Label();
        result.setWrapText(true);
        content.getChildren().setAll(
            new Label(Messages.get("tools.translatePackage")),
            new Label(Messages.get("settings.language") + ": "
                + Messages.getLocale().getDisplayLanguage(Messages.getLocale())),
            id, name, description,
            defaultButton(Messages.get("gui.save"), () -> {
                try {
                    result.setText(packages.savePackageTranslation(Long.parseLong(id.getText().trim()),
                        name.getText(), description.getText()).message());
                } catch (NumberFormatException e) {
                    result.setText(Messages.get("error.idNotANumber"));
                }
            }),
            result,
            button(Messages.get("tools.back"), () -> showPackages(stage)));
    }

    private void queryUsers(Label result) {
        QueryResult<Users> users = auth.listUsers();
        if (!users.success()) {
            result.setText(users.message());
            return;
        }
        if (users.items().isEmpty()) {
            result.setText(Messages.get("users.none"));
            return;
        }

        StringBuilder lines = new StringBuilder(Messages.get("users.listHeading") + "\n");
        for (Users user : users.items()) {
            lines.append(Messages.get("package.id")).append(" ").append(user.getId()).append(" - ")
                .append(user.getUsername()).append(" (").append(user.getEmail())
                .append(")\n");
        }
        result.setText(lines.toString());
    }

    private void showFileCreation(Stage stage) {
        showFileForm(stage, "gui.createHeading", "gui.fileNameToCreate", "gui.create",
            this::createFile, false);
    }

    private void showFileDeletion(Stage stage) {
        showFileForm(stage, "gui.deleteHeading", "gui.fileNameToDelete", "gui.delete",
            this::deleteFile, true);
    }

    private void showFileForm(Stage stage, String headingKey, String nameKey, String actionKey,
                              BiFunction<String, String, String> operation, boolean confirmFirst) {
        TextField fileName = field(Messages.get(nameKey));
        TextField directory = field(Messages.get("file.directory"));
        Label result = new Label();
        result.setWrapText(true);

        Button submit = button(Messages.get(actionKey), () -> {
            if (fileName.getText().isBlank() || directory.getText().isBlank()) {
                result.setText(Messages.get("file.prompt"));
                return;
            }
            if (confirmFirst
                && !confirm(Messages.get("confirm.deleteFile") + " " + fileName.getText())) {
                return;
            }
            result.setText(operation.apply(directory.getText(), fileName.getText()));
        });
        submit.setDefaultButton(!confirmFirst);

        content.getChildren().setAll(
            new Label(Messages.get(headingKey)), fileName, directory,
            submit,
            result,
            button(Messages.get("tools.back"), () -> showTools(stage)));
    }

    private String createFile(String directory, String fileName) {
        try {
            Path file = Path.of(directory).resolve(fileName);
            return CreateFile.create(file)
                ? Messages.get("file.created") + " " + file.toAbsolutePath()
                : Messages.get("file.exists") + " " + file.toAbsolutePath();
        } catch (IOException | InvalidPathException e) {
            return Messages.get("error.createFile") + " " + e.getMessage();
        }
    }

    private String deleteFile(String directory, String fileName) {
        try {
            return DeleteFile.delete(Path.of(directory).resolve(fileName))
                ? Messages.get("file.deleted")
                : Messages.get("file.notDeleted");
        } catch (InvalidPathException e) {
            return Messages.get("error.deleteFile") + " " + e.getMessage();
        }
    }

    private void showAddPackage(Stage stage) {
        TextField id = field(Messages.get("package.id"));
        TextField repositoryId = field(Messages.get("package.repositoryId"));
        TextField name = field(Messages.get("package.name"));
        TextField description = field(Messages.get("package.description"));
        Label result = new Label();
        result.setWrapText(true);

        content.getChildren().setAll(
            new Label(Messages.get("tools.addPackage")), id, repositoryId, name, description,
            defaultButton(Messages.get("gui.save"), () -> result.setText(savePackage(
                id.getText(), repositoryId.getText(), name.getText(), description.getText()))),
            result,
            button(Messages.get("tools.back"), () -> showTools(stage)));
    }

    private String savePackage(String id, String repositoryId, String name, String description) {
        try {
            return packages.addPackage(Long.parseLong(id.trim()), Long.parseLong(repositoryId.trim()),
                name, description).message();
        } catch (NumberFormatException e) {
            return Messages.get("error.idNotANumber");
        }
    }

    private void showRemovePackage(Stage stage) {
        Label result = new Label();
        result.setWrapText(true);

        ChoiceBox<Package> choices = new ChoiceBox<>();
        choices.setMaxWidth(Double.MAX_VALUE);
        choices.setConverter(new StringConverter<>() {
            @Override
            public String toString(Package item) {
                return item == null ? "" : item.getId() + " - " + item.getName();
            }

            @Override
            public Package fromString(String text) {
                return null;
            }
        });
        fillPackageChoices(choices, result);

        content.getChildren().setAll(
            new Label(Messages.get("tools.removePackage")), choices,
            button(Messages.get("gui.delete"), () -> {
                Package selected = choices.getValue();
                if (selected == null) {
                    result.setText(Messages.get("package.none"));
                    return;
                }
                if (!confirm(Messages.get("confirm.deletePackage") + " " + selected.getName())) {
                    return;
                }
                result.setText(packages.removePackage(selected.getId()).message());
                fillPackageChoices(choices, new Label());
            }),
            result,
            button(Messages.get("tools.back"), () -> showTools(stage)));
    }

    private void fillPackageChoices(ChoiceBox<Package> choices, Label result) {
        QueryResult<Package> listed = packages.listPackages();
        choices.getItems().clear();
        if (!listed.success()) {
            result.setText(listed.message());
            return;
        }
        if (listed.items().isEmpty()) {
            result.setText(Messages.get("package.none"));
            return;
        }
        choices.getItems().setAll(listed.items());
        choices.getSelectionModel().selectFirst();
    }

    private void showAddRepository(Stage stage) {
        TextField id = field(Messages.get("repository.id"));
        TextField name = field(Messages.get("repository.name"));
        Label result = new Label();
        result.setWrapText(true);

        content.getChildren().setAll(
            new Label(Messages.get("tools.addRepository")), id, name,
            defaultButton(Messages.get("gui.save"), () -> result.setText(saveRepository(id.getText(), name.getText()))),
            result,
            button(Messages.get("tools.back"), () -> showTools(stage)));
    }

    private String saveRepository(String id, String name) {
        try {
            return packages.createRepository(Long.parseLong(id.trim()), name).message();
        } catch (NumberFormatException e) {
            return Messages.get("error.idNotANumber");
        }
    }

    private static TextField field(String prompt) {
        TextField field = new TextField();
        field.setPromptText(prompt);
        return field;
    }

    private static boolean databaseOnline() {
        try (java.sql.Connection ignored = database.Connection.connect()) {
            return true;
        } catch (SQLException e) {
            return false;
        }
    }

    private static boolean confirm(String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, message,
            ButtonType.OK, ButtonType.CANCEL);
        alert.setHeaderText(null);
        return alert.showAndWait().filter(ButtonType.OK::equals).isPresent();
    }

    private static Button button(String title, Runnable action) {
        Button button = new Button(title);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setOnAction(event -> action.run());
        return button;
    }

    private static Button defaultButton(String title, Runnable action) {
        Button button = button(title, action);
        button.setDefaultButton(true);
        return button;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
