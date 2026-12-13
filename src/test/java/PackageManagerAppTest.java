import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.util.Locale;
import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import i18n.Messages;
import auth.SessionContext;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.stage.Window;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import support.TestData;
import support.TestDatabase;

class PackageManagerAppTest {
    private Stage stage;

    @BeforeAll
    static void startJavaFx() {
        if (!hasDisplay()) return;
        Platform.startup(() -> {});
        Platform.setImplicitExit(false);
    }

    @BeforeEach
    void requireDisplay() {
        assumeTrue(hasDisplay(), "JavaFX UI tests require a display (for example, Xvfb)");
    }

    @AfterEach
    void closeStage() throws Exception {
        if (stage != null) {
            onFx(() -> {
                stage.close();
                SessionContext.getInstance().logout();
                Messages.setLocale(Locale.ENGLISH);
                return null;
            });
        }
    }

    @Test
    void navigatesThroughScreensAndUpdatesStatus() throws Exception {
        openApp();
        onFx(() -> {
            assertEquals("pakettimies", stage.getTitle());
            click("Continue as guest");
            click("Status");
            assertEquals("STATUS", heading());
            assertTrue(labels().contains("Database: ONLINE"));
            click("Back");
            click("Settings");
            assertEquals("SETTINGS", heading());
            click("Back");
            click("Tools");
            assertEquals("TOOLS", heading());
            click("Update");
            assertEquals("Updating...", result());
            click("Back");
            assertEquals("pakettimies", heading());
            click("Quit");
            assertFalse(stage.isShowing());
            return null;
        });
    }

    @Test
    void createsAndDeletesFilesWithFeedback(@TempDir Path directory) throws Exception {
        openApp();
        onFx(() -> {
            click("Continue as guest");
            click("Tools");
            click("Add");
            click("Create");
            assertEquals("Enter a file name and directory path.", result());
            field("File name to create").setText("example.txt");
            field(Messages.get("file.directory")).setText(directory.toString());
            click("Create");
            assertTrue(result().contains("Created at:"));
            click("Create");
            assertTrue(result().contains("File already exists:"));
            click("Back");
            click("Remove");
            click("Delete");
            assertEquals("Enter a file name and directory path.", result());
            field("File name to delete").setText("example.txt");
            field(Messages.get("file.directory")).setText(directory.toString());
            acceptNextDialog();
            click("Delete");
            assertEquals("File deleted.", result());
            acceptNextDialog();
            click("Delete");
            assertEquals("File not found or could not be deleted.", result());
            return null;
        });
        assertFalse(Files.exists(directory.resolve("example.txt")));
    }

    @Test
    void queriesUsersAndValidatesPackageCreation() throws Exception {
        try (Connection connection = TestDatabase.connect(); TestData data = new TestData(connection)) {
            long id = 870_001;
            var owner = data.user(id);
            data.repository(id, id);
            data.cleanup(() -> data.packages.delete(id));
            openApp();
            onFx(() -> {
                click("Continue as guest");
                click("Tools");
                click("Query");
                assertTrue(result().contains(owner.getUsername()));
                click("Back");
                SessionContext.getInstance().login(owner);
                click("Tools");
                click("Add package");
                click("Save");
                assertEquals("ID must be a number", result());
                field(Messages.get("package.id")).setText(Long.toString(id));
                field(Messages.get("package.repositoryId")).setText(Long.toString(id));
                click("Save");
                assertEquals("Invalid input", result());
                field(Messages.get("package.name")).setText("  GUI package  ");
                field(Messages.get("package.description")).setText("  Created from UI  ");
                field(Messages.get("package.id")).setText("not a number");
                click("Save");
                assertEquals("ID must be a number", result());
                field(Messages.get("package.id")).setText(Long.toString(id));
                click("Save");
                assertEquals("Package added: GUI package", result());
                return null;
            });
            assertEquals("GUI package", data.packages.findById(id).getName());
            assertEquals("Created from UI", data.packages.findById(id).getDescription());
        }
    }

    @Test
    void ownerCanSaveAndBrowseLocalizedPackageContent() throws Exception {
        try (Connection connection = TestDatabase.connect(); TestData data = new TestData(connection)) {
            long id = 870_002;
            var owner = data.user(id);
            data.repository(id, id);
            data.pkg(id, id);
            openApp();
            onFx(() -> {
                click("Continue as guest");
                SessionContext.getInstance().login(owner);
                click("Tools");
                Messages.setLocale(Locale.forLanguageTag("fi"));
                click("Browse packages");
                click(Messages.get("tools.translatePackage"));
                field(Messages.get("package.id")).setText(Long.toString(id));
                field(Messages.get("package.name")).setText("Suomenkielinen paketti");
                field(Messages.get("package.description")).setText("Paketin kuvaus");
                click(Messages.get("gui.save"));
                assertEquals(Messages.get("package.translationSaved"), result());
                click(Messages.get("tools.back"));
                ScrollPane list = (ScrollPane) content().getChildren().get(1);
                VBox rows = (VBox) list.getContent();
                assertTrue(rows.getChildren().stream().filter(Label.class::isInstance)
                    .map(Label.class::cast).anyMatch(label -> label.getText()
                        .contains("Suomenkielinen paketti\nPaketin kuvaus")));
                return null;
            });
        }
    }

    private void openApp() throws Exception {
        onFx(() -> {
            stage = new Stage();
            acceptNextDialog();
            new PackageManagerApp().start(stage);
            return null;
        });
    }

    private static void acceptNextDialog() {
        // showAndWait processes this callback once the dialog is visible.
        Platform.runLater(() -> {
            for (Window window : Window.getWindows()) {
                if (window.getScene().getRoot() instanceof DialogPane dialog
                    && dialog.lookupButton(ButtonType.OK) instanceof Button button) {
                    button.fire();
                    return;
                }
            }
        });
    }

    private VBox content() {
        return (VBox) stage.getScene().getRoot();
    }

    private void click(String text) {
        for (Node node : content().getChildren()) {
            if (node instanceof Button button && button.getText().equals(text)) {
                button.fire();
                return;
            }
        }
        throw new AssertionError("Button not found: " + text);
    }

    private TextField field(String prompt) {
        for (Node node : content().getChildren()) {
            if (node instanceof TextField field && field.getPromptText().equals(prompt)) {
                return field;
            }
        }
        throw new AssertionError("Field not found: " + prompt);
    }

    private String heading() {
        return ((Label) content().getChildren().get(0)).getText();
    }

    private String result() {
        String value = null;
        for (Node node : content().getChildren()) {
            if (node instanceof Label label) value = label.getText();
        }
        return value;
    }

    private java.util.List<String> labels() {
        java.util.List<String> values = new java.util.ArrayList<>();
        for (Node node : content().getChildren()) {
            if (node instanceof Label label) values.add(label.getText());
        }
        return values;
    }

    private static <T> T onFx(Callable<T> action) throws Exception {
        FutureTask<T> task = new FutureTask<>(action);
        Platform.runLater(task);
        try {
            return task.get(15, TimeUnit.SECONDS);
        } catch (TimeoutException timeout) {
            task.cancel(false);
            throw new AssertionError("JavaFX action did not complete within 15 seconds", timeout);
        }
    }

    private static boolean hasDisplay() {
        String os = System.getProperty("os.name").toLowerCase(Locale.ROOT);
        if (os.startsWith("windows") || os.startsWith("mac")) {
            return !java.awt.GraphicsEnvironment.isHeadless();
        }
        String display = System.getenv("DISPLAY");
        return display != null && !display.isBlank();
    }
}
