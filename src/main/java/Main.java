import java.sql.SQLException;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;
import java.util.Locale;

import models.Users;
import services.UsersService;
import models.Package;
import services.PackageService;

import fileControl.CreateFile;
import fileControl.DeleteFile;
import i18n.Messages;
import validation.InputValidator;

import static ui.ConsoleStyle.BG_BLACK;
import static ui.ConsoleStyle.BG_DARK;
import static ui.ConsoleStyle.BORDER;
import static ui.ConsoleStyle.CLEAR_SCREEN;
import static ui.ConsoleStyle.CYAN;
import static ui.ConsoleStyle.GOLD;
import static ui.ConsoleStyle.GREEN;
import static ui.ConsoleStyle.ORANGE;
import static ui.ConsoleStyle.PURPLE;
import static ui.ConsoleStyle.RED;
import static ui.ConsoleStyle.RESET;
import static ui.ConsoleStyle.WHITE;
import static ui.ConsoleStyle.pad;

public class Main {

    private static Scanner scanner;
    private static boolean running = true;

    public static void main(String[] args) {
        scanner = new Scanner(System.in);
        running = true;

        while (running) {
            render();
            String input = readLine();
            if (input == null) {
                break;
            }
            handleInput(input.trim());
        }

        clearScreen();
        System.out.println(GOLD + Messages.get("app.goodbye")  + RESET);
    }

    private static void render() {
        clearScreen();
        System.out.println(BG_BLACK + GOLD + BORDER);
        System.out.println(GOLD + "|              pakettimies             |");
        System.out.println(GOLD + BORDER);
        System.out.println(GOLD + "|                                      |");
        System.out.println(GOLD + "|  " + CYAN + "[1] " + WHITE + pad(Messages.get("menu.status"), 32) + GOLD + "|");
        System.out.println(GOLD + "|  " + PURPLE + "[2] " + WHITE + pad(Messages.get("menu.tools"), 32) + GOLD + "|");
        System.out.println(GOLD + "|  " + ORANGE + "[3] " + WHITE + pad(Messages.get("menu.settings"), 32) + GOLD + "|");
        System.out.println(GOLD + "|  " + RED + "[q] " + WHITE + pad(Messages.get("menu.quit"), 32) + GOLD + "|");
        System.out.println(GOLD + "|                                      |");
        System.out.println(GOLD + BORDER + RESET);

        System.out.print(BG_BLACK + CYAN + "> " + WHITE);
    }

    private static void handleInput(String input) {

        switch (input.toLowerCase()) {

            case "1", "status" -> showStatus();

            case "2", "tools" -> showTools();

            case "3", "settings" -> showSettings();

            case "q", "quit", "exit" -> running = false;

            default -> {
                System.out.println(RED + Messages.get("error.unknownCommand") + " " + WHITE + input + RESET);
                waitForEnter();
            }
        }
    }

    private static void showStatus() {
        clearScreen();

        System.out.println(BG_DARK + CYAN + BORDER);
        System.out.println(CYAN + "| " + GOLD + pad(Messages.get("status.heading"), 37) + CYAN + "|");
        System.out.println(CYAN + BORDER + RESET);
        System.out.println(WHITE + "\n  " + Messages.get("status.system") + " " + GREEN + Messages.get("status.online"));
        System.out.println(WHITE + "  " + Messages.get("status.database") + " " + ORANGE + Messages.get("status.notReady") + RESET);

        waitForEnter();
    }

    private static void showTools() {
        clearScreen();
        printToolsMenu();

        String toolChoice = readLine();
        if (toolChoice == null) {
            return;
        }

        handleToolChoice(toolChoice);
        waitForEnter();
    }

    private static void printToolsMenu() {
        System.out.println(BG_DARK + PURPLE + BORDER);
        System.out.println(PURPLE + "| " + GOLD + pad(Messages.get("tools.heading"), 37) + PURPLE + "|");
        System.out.println(PURPLE + BORDER + RESET);
        System.out.println(CYAN + "\n  [1] " + WHITE + Messages.get("tools.update"));
        System.out.println(PURPLE + "  [2] " + WHITE + Messages.get("tools.query"));
        System.out.println(GREEN + "  [3] " + WHITE + Messages.get("tools.add"));
        System.out.println(RED + "  [4] " + WHITE + Messages.get("tools.remove"));
        System.out.println(ORANGE + "  [5] " + WHITE + Messages.get("tools.addPackage"));
        System.out.println(ORANGE + "  [q] " + WHITE + Messages.get("tools.back") + RESET);
        System.out.print(CYAN + "\n> " + WHITE);
    }

    private static void handleToolChoice(String toolChoice) {
        switch (toolChoice) {
            case "1", "update", "Update" -> System.out.println(
                CYAN + "  [1] " + WHITE + Messages.get("tools.updating") + RESET);

            case "2", "Query", "query" -> listUsers();

            case "3", "Add", "add" -> createFile();

            case "4", "Remove", "remove" -> deleteFile();

            case "5", "Add package", "add package" -> addPackage();

            default -> {
                // "q" and any unknown input simply return to the main menu.
            }
        }
    }

    private static void listUsers() {
        try (java.sql.Connection connection = database.Connection.connect()) {
            List<Users> users = new UsersService(connection).findAll();

            System.out.println(Messages.get("users.listHeading"));
            if (users.isEmpty()) {
                System.out.println(Messages.get("users.none"));
            } else {
                for (Users user : users) {
                    System.out.println("ID " + user.getId() + " - " + user.getUsername()
                        + " (" + user.getEmail() + ")");
                }
            }
        } catch (SQLException e) {
            System.err.println(Messages.get("error.loadUsers") + " " + e.getMessage());
        }
    }

    private static void createFile() {
        try {
            Path path = readFilePath();
            if (path != null) {
                System.out.println(CreateFile.create(path)
                    ? Messages.get("file.created") + " " + path.toAbsolutePath()
                    : Messages.get("file.exists") + " " + path.toAbsolutePath());
            }
        } catch (Exception e) {
            System.err.println(Messages.get("error.createFile") + " " + e.getMessage());
        }
    }

    private static void deleteFile() {
        try {
            Path path = readFilePath();
            if (path != null) {
                System.out.println(DeleteFile.delete(path)
                    ? Messages.get("file.deleted")
                    : Messages.get("file.notDeleted"));
            }
        } catch (Exception e) {
            System.err.println(Messages.get("error.deleteFile") + " " + e.getMessage());
        }
    }

    private static void addPackage() {
        System.out.print(ORANGE + Messages.get("package.id") + " ");
        String idText = readLine();
        System.out.print(ORANGE + Messages.get("package.repositoryId") + " ");
        String repoIdText = readLine();
        System.out.print(ORANGE + Messages.get("package.name") + " ");
        String name = readLine();
        System.out.print(ORANGE + Messages.get("package.description") + " ");
        String description = readLine();

        if (idText == null || repoIdText == null
            || name == null || description == null) {
            return;
        }

        if (!InputValidator.isValidPackage(name, description)) {
            System.out.println(RED + Messages.get("error.invalidInput") + RESET);
            return;
        }

        String cleanName = InputValidator.sanitize(name);
        String cleanDescription = InputValidator.sanitize(description);

        try (java.sql.Connection connection = database.Connection.connect()) {
            long id = Long.parseLong(idText.trim());
            long repositoryId = Long.parseLong(repoIdText.trim());
            new PackageService(connection).create(
                new Package(id, repositoryId, cleanName, cleanDescription));
            System.out.println(GREEN + Messages.get("package.added") + " " + WHITE + cleanName + RESET);
        } catch (NumberFormatException e) {
            System.out.println(RED + Messages.get("error.idNotANumber") + RESET);
        } catch (SQLException e) {
            System.err.println(RED + Messages.get("error.addPackage") + " " + e.getMessage());
        }
    }

    private static void showSettings() {
        clearScreen();

        System.out.println(BG_DARK + ORANGE + BORDER);
        System.out.println(ORANGE + "| " + GOLD + pad(Messages.get("settings.heading"), 37) + ORANGE + "|");
        System.out.println(ORANGE + BORDER + RESET);
        System.out.println(WHITE + "\n  " + Messages.get("settings.language") + RESET);
        System.out.println(CYAN + "  [1] " + WHITE + Messages.get("settings.english"));
        System.out.println(PURPLE + "  [2] " + WHITE + Messages.get("settings.finnish"));
        System.out.println(GREEN + "  [3] " + WHITE + Messages.get("settings.arabic"));
        System.out.println(ORANGE + "  [4] " + WHITE + Messages.get("settings.japanese"));
        System.out.println(RED + "  [q] " + WHITE + Messages.get("tools.back") + RESET);
        System.out.print(CYAN + "\n> " + WHITE);

        String choice = readLine();
        if (choice == null) {
            return;
        }

        Locale selected = localeFor(choice.trim().toLowerCase());
        if (selected != null) {
            Messages.setLocale(selected);
            System.out.println(GREEN + Messages.get("settings.changed") + RESET);
        }

        waitForEnter();
    }

    private static Locale localeFor(String choice) {
        return switch (choice) {
            case "1", "en", "english" -> Locale.ENGLISH;
            case "2", "fi", "suomi" -> Locale.forLanguageTag("fi");
            case "3", "ar" -> Locale.forLanguageTag("ar");
            case "4", "ja" -> Locale.forLanguageTag("ja");
            default -> null;
        };
    }

    private static Path readFilePath() {
        System.out.print(Messages.get("file.name") + " ");
        String fileName = readLine();
        if (fileName == null) {
            return null;
        }
        System.out.print(Messages.get("file.directory") + " ");
        String directory = readLine();
        if (directory == null) {
            return null;
        }
        if (fileName.isBlank() || directory.isBlank()) {
            System.out.println(Messages.get("file.prompt"));
            return null;
        }
        return Path.of(directory).resolve(fileName);
    }

    private static void waitForEnter() {
        System.out.print(GOLD + Messages.get("app.pressEnter") + RESET);
        readLine();
    }

    private static String readLine() {
        if (!scanner.hasNextLine()) {
            running = false;
            return null;
        }
        return scanner.nextLine();
    }

    private static void clearScreen() {
        System.out.print(CLEAR_SCREEN);
        System.out.flush();
    }

}
