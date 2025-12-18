package org.example.ui;

public class TextFormatter {
    public enum Colors {
        RED("\u001B[31m"),
        GREEN("\u001B[32m"),
        YELLOW("\u001B[33m"),
        BLUE("\u001B[34m"),
        PURPLE("\u001B[35m"),
        CYAN("\u001B[36m"),
        RESET("\u001B[0m");

        private final String code;

        Colors(String code) {
            this.code = code;
        }

        public String getCode() {
            return code;
        }
    }


    public static String bold(String text) {
        return "\033[1m" + text + "\u001B[0m";
    }
    public static String italic(String text) {
        return "\033[3m" + text + "\u001B[0m";
    }

    public static String printColored(String text, Colors color) {
        return color.getCode() + text + Colors.RESET.getCode();
    }
    public static String error(String message) {
        return printColored(message, Colors.RED);
    }
    public static String success(String message) {
        return printColored(message, Colors.GREEN);
    }
    public static String info(String message) {
        return printColored(message, Colors.YELLOW);
    }
}
