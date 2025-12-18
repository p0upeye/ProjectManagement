package org.example.ui.menu;

import org.example.ui.TextFormatter;

import java.util.Scanner;

public abstract class BaseMenu {
    protected final Scanner scanner;
    protected static final String SEPARATOR_CHAR = "—";
    protected static final String PRESS_ENTER_MSG = "\n(Press Enter to continue)";

    public BaseMenu(Scanner scanner) {
        this.scanner = scanner;
    }

    public abstract void show();

    public static void printHeader(String title) {
        System.out.println(title);
        System.out.println(SEPARATOR_CHAR.repeat(title.length()));
    }

    protected void waitForEnter() {
        System.out.print(TextFormatter.italic(PRESS_ENTER_MSG));
        scanner.nextLine();
        System.out.println();
    }

    protected boolean confirmAction(String message) {
        System.out.print(message + " (yes/no): ");
        String confirm = scanner.nextLine().trim().toLowerCase();
        return confirm.equals("yes") || confirm.equals("y");
    }

    protected Integer readOptionalInt() {
        String input = scanner.nextLine().trim();

        if(input.isEmpty()) {
            return null;
        }

        try {
            return Integer.parseInt(input);
        } catch(NumberFormatException e) {
            System.err.println("Invalid number format!");
            return null;
        }
    }
}
