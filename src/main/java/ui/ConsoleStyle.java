package ui;

public final class ConsoleStyle {

    public static final String RESET = "\033[0m";

    public static final String BG_DARK = "\033[48;2;20;20;25m";
    public static final String BG_BLACK = "\033[48;2;4;4;10m";

    public static final String WHITE = "\033[38;2;230;230;230m";
    public static final String CYAN = "\033[38;2;80;220;255m";
    public static final String GOLD = "\033[38;2;255;205;80m";
    public static final String GREEN = "\033[38;2;100;230;140m";
    public static final String PURPLE = "\033[38;2;190;130;255m";
    public static final String RED = "\033[38;2;255;95;110m";
    public static final String ORANGE = "\033[38;2;255;165;75m";

    public static final String BORDER = "+--------------------------------------+";

    public static final String CLEAR_SCREEN = "\033[H\033[2J";

    private ConsoleStyle() {
    }

    public static String pad(String text, int width) {
        return text.length() >= width
            ? text.substring(0, width)
            : text + " ".repeat(width - text.length());
    }
}
