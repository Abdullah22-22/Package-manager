
package validation;

public class InputValidator {

    public static boolean isValidInput(String input) {
        return input != null && !input.isBlank();
    }

    public static String sanitize(String input) {
        return input == null ? "" : input.trim();
    }

    public static boolean isValidEmail(String email) {
        if (!isValidInput(email)) {
            return false;
        }

        int atIndex = email.indexOf('@');
        int dotIndex = email.lastIndexOf('.');

        if (atIndex <= 0
            || atIndex != email.lastIndexOf('@')
            || dotIndex <= atIndex + 1
            || dotIndex >= email.length() - 1) {
            return false;
        }

        for (int i = 0; i < email.length(); i++) {
            char c = email.charAt(i);

            if (c == ' ' || c == '\t' || c == '\n'
                || c == '\r' || c == '\f' || c == '\u000B') {
                return false;
            }
        }

        return true;
    }

    public static boolean isValidRepositoryName(String name) {
        return isValidInput(name);
    }

    public static boolean isValidPackage(String name, String description) {
        return isValidInput(name) && isValidInput(description);
    }

    public static boolean isValidVersion(double versionNumber, java.util.Date releaseDate) {
        return versionNumber >= 0 && releaseDate != null;
    }
}

