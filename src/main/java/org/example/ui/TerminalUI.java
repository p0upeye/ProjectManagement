package org.example.ui;

import org.example.config.DatabaseConnection;
import org.example.config.DatabaseInitializer;
import org.example.service.ProjectService;
import org.example.service.TaskService;
import org.example.service.UserService;
import org.example.ui.menu.ProjectMenu;
import org.example.ui.menu.TaskMenu;
import org.example.ui.menu.UserMenu;

import java.util.Scanner;

import static org.example.ui.menu.BaseMenu.printHeader;
import static org.example.ui.TextFormatter.*;

public class TerminalUI {
    private final Scanner scanner;
    private final UserMenu userMenu;
    private final ProjectMenu projectMenu;
    private final TaskMenu taskMenu;

    private static final String VERSION = printColored("v1.0", Colors.BLUE);

    public TerminalUI() {
        this.scanner = new Scanner(System.in);

        UserService userService = new UserService();
        ProjectService projectService = new ProjectService();
        TaskService taskService = new TaskService();

        this.userMenu = new UserMenu(scanner, userService);
        this.projectMenu = new ProjectMenu(scanner, projectService, taskService);
        this.taskMenu = new TaskMenu(scanner, taskService, userService, projectService);
    }

    static {
        System.out.println("╔══════════════════════════════════════════╗");
        System.out.println("║         Project Management  " + VERSION + "         ║");
        System.out.println("║             Terminal Edition             ║");
        System.out.println("╚══════════════════════════════════════════╝\n");

        System.out.println("[terminal] Initializing database structure...");
        if(DatabaseInitializer.initializeDatabase()) {
            System.out.println(success("Database initialized successfully! :)\n"));
        } else {
            System.out.println(error("Failed to initialize database structure. :("));
            System.exit(1);
        }
    }

    public void start() {
        boolean exit = false;

        while(!exit) {
            printMainMenu();
            int choice = scanner.nextInt();
            scanner.nextLine();

            System.out.println();

            switch(choice) {
                case 1 -> userMenu.show();
                case 2 -> projectMenu.show();
                case 3 -> taskMenu.show();
                case 4 -> testConnection();
                case 0 -> {
                    System.out.println("Exit...");
                    exit = true;
                }
                default -> System.out.println(error("Invalid choice.\n"));
            }
        }

        scanner.close();
    }

    private void printMainMenu() {
        printHeader("MAIN MENU");
        System.out.println("[KEY] ACTION");
        System.out.println("[ 1 ] User Management");
        System.out.println("[ 2 ] Project Management");
        System.out.println("[ 3 ] Task Management");
        System.out.println("[ 4 ] Test DB Connection");
        System.out.println("[ 0 ] Exit");

        System.out.print("\n[terminal] main> ");
    }

    private void testConnection() {
        printHeader("TEST DATABASE CONNECTION");
        System.out.println("[terminal] Testing database connection...");

        if(!DatabaseConnection.testConnection()) {
            System.out.println(error("Database connection failed. :("));
            System.out.println();
            return;
        }

        System.out.println(success("Database connection successful. :)"));
        System.out.println();
    }
}
