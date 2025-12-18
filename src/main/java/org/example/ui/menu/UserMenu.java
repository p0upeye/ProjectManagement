package org.example.ui.menu;

import org.example.model.User;
import org.example.service.UserService;

import java.util.Scanner;

import static org.example.ui.TextFormatter.*;

public class UserMenu extends BaseMenu {
    private final UserService userService;

    public UserMenu(Scanner scanner, UserService userService) {
        super(scanner);
        this.userService = userService;
    }

    @Override
    public void show() {
        boolean backToMain = false;

        while(!backToMain) {
            printHeader("USER MANAGEMENT");
            System.out.println("[KEY] ACTION");
            System.out.println("[ 1 ] Create User");
            System.out.println("[ 2 ] View Users");
            System.out.println("[ 3 ] Update User");
            System.out.println("[ 4 ] Delete User");
            System.out.println("[ 0 ] Back to Main Menu");

            System.out.print("\n[terminal] user> ");
            int choice = scanner.nextInt();
            scanner.nextLine();

            System.out.println();

            switch(choice) {
                case 1 -> createUser();
                case 2 -> viewUsers();
                case 3 -> updateUser();
                case 4 -> deleteUser();
                case 0 -> backToMain = true;
                default -> System.out.println(error("Invalid choice. Please try again.\n"));
            }
        }
    }

    private void createUser() {
        printHeader("USER MANAGEMENT > CREATE USER");
        System.out.print("Enter user name: ");
        String name = scanner.nextLine().trim();

        User user = userService.createUser(name);

        if(user != null) {
            System.out.println(success("User created successfully with ID: " + user.getId()));
        }
        System.out.println();
    }

    private void viewUsers() {
        printHeader("USER MANAGEMENT > VIEW USERS");
        userService.displayAllUsers();
        waitForEnter();
    }

    private void updateUser() {
        printHeader("USER MANAGEMENT > UPDATE USER");
        System.out.print("Enter user ID to update: ");
        int userId = scanner.nextInt();
        scanner.nextLine();

        System.out.print("Enter new user name: ");
        String newName = scanner.nextLine().trim();

        User user = userService.updateUser(userId, newName);

        if(user != null) {
            System.out.println(success("User updated successfully."));
        }
        System.out.println();
    }

    private void deleteUser() {
        printHeader("USER MANAGEMENT > DELETE USER");
        System.out.print("Enter user ID to delete (or leave empty to cancel): ");
        Integer userId = readOptionalInt();

        if(userId == null || !confirmAction("Are you sure you want to delete user with ID " + userId + "?")) {
            System.out.println(info("User deletion cancelled."));
            System.out.println();
            return;
        }

        if(userService.deleteUser(userId)) {
            System.out.println(success("User deleted successfully."));
        }
        else {
            System.out.println(error("Failed to delete user. User may not exist."));
        }
        System.out.println();
    }
}
