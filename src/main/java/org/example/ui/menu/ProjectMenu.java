package org.example.ui.menu;

import org.example.model.Project;
import org.example.service.ProjectService;
import org.example.service.TaskService;

import java.time.LocalDate;
import java.util.Scanner;

import static org.example.ui.TextFormatter.*;

public class ProjectMenu extends BaseMenu {
    private final ProjectService projectService;
    private final TaskService taskService;

    public ProjectMenu(Scanner scanner, ProjectService projectService, TaskService taskService) {
        super(scanner);
        this.projectService = projectService;
        this.taskService = taskService;
    }

    @Override
    public void show() {
        boolean backToMain = false;

        while(!backToMain) {
            printHeader("PROJECT MANAGEMENT");
            System.out.println("[KEY] ACTION");
            System.out.println("[ 1 ] Create Project");
            System.out.println("[ 2 ] View Projects");
            System.out.println("[ 3 ] Update Project");
            System.out.println("[ 4 ] Delete Project");
            System.out.println("[ 5 ] View Tasks by Project");
            System.out.println("[ 0 ] Back to Main Menu");

            System.out.print("\n[terminal] project> ");
            int choice = scanner.nextInt();
            scanner.nextLine();

            System.out.println();

            switch(choice) {
                case 1 -> createProject();
                case 2 -> viewProjects();
                case 3 -> updateProject();
                case 4 -> deleteProject();
                case 5 -> viewTasksByProject();
                case 0 -> backToMain = true;
                default -> {
                    System.out.println(error("Invalid choice. Please try again."));
                    System.out.println();
                }
            }
        }
    }

    private void createProject() {
        printHeader("PROJECT MANAGEMENT > CREATE PROJECT");
        System.out.print("Enter project name: ");
        String name = scanner.nextLine().trim();

        System.out.print("Enter project description: ");
        String description  = scanner.nextLine().trim();

        System.out.print("Enter project start date (yyyy-MM-dd) or leave empty for today: ");
        String startDateInput = scanner.nextLine().trim();

        if(startDateInput.isEmpty()) {
            startDateInput = LocalDate.now().toString();
        }

        System.out.print("Enter project end date (yyyy-MM-dd): ");
        String endDateInput = scanner.nextLine().trim();

        if(endDateInput.isEmpty()) {
            System.out.println(error("Project end date is required."));
            System.out.println();
            return;
        }

        LocalDate startDate;
        LocalDate endDate;
        try {
            startDate = LocalDate.parse(startDateInput);
            endDate = LocalDate.parse(endDateInput);
        } catch(Exception e) {
            System.out.println("Invalid date format. Please use yyyy-MM-dd.");
            System.out.println();
            return;
        }

        Project project = projectService.createProject(name, description, startDate, endDate);

        if(project != null) {
            System.out.println(success("Project created successfully with ID: " + project.getId()));
        }
        System.out.println();
    }

    private void viewProjects() {
        printHeader("PROJECT MANAGEMENT > VIEW PROJECTS");
        projectService.displayAllProjects();
        waitForEnter();
    }

    private void updateProject() {
        printHeader("PROJECT MANAGEMENT > UPDATE PROJECT");
        System.out.print("Enter project ID to update: ");
        int projectId = scanner.nextInt();
        scanner.nextLine();

        Project project = projectService.getProjectById(projectId);
        if(project == null) {
            System.out.println(error("Project not found.\n"));
            return;
        }

        String newName = null;
        String newDescription = null;
        LocalDate newStartDate = null;
        LocalDate newEndDate = null;

        boolean running = true;
        while(running) {
            System.out.printf(bold(printColored("Current values:\n", Colors.BLUE)) +
                    """
                    Name        | %s
                    Description | %s
                    Start date  | %s
                    End date    | %s
                    %n""",
                    newName != null ? newName : project.getName(),
                    newDescription != null ? newDescription : project.getDescription(),
                    newStartDate != null ? newStartDate : project.getStartDate(),
                    newEndDate != null ? newEndDate : project.getEndDate());
            System.out.println("""
                    Choose field to update:
                    [ 1 ] Name
                    [ 2 ] Description
                    [ 3 ] Start date
                    [ 4 ] End date
                    [ 0 ] Save & exit
                    """);

            System.out.print("Your choice: ");
            String choice = scanner.nextLine().trim();

            switch(choice) {
                case "1" -> newName = updateNameSubmenu(newName);
                case "2" -> newDescription = updateDescriptionSubmenu();
                case "3" -> newStartDate = updateStartDateSubmenu(newStartDate);
                case "4" -> newEndDate = updateEndDateSubmenu(newEndDate);
                case "0" -> running = false;
                default -> System.out.println(error("Invalid option.\n"));
            }
        }

        Project updated = projectService.updateProject(
                projectId,
                newName,
                newDescription,
                newStartDate,
                newEndDate
        );
        if(updated != null) {
            System.out.println(success("Project updated successfully."));
        }
        System.out.println();
    }

    private String updateNameSubmenu(String current) {
        System.out.print("Enter new name (empty = keep): ");
        String input = scanner.nextLine().trim();
        System.out.println();

        return input.isEmpty() ? current : input;
    }

    private String updateDescriptionSubmenu() {
        System.out.print("Enter new description (empty = keep): ");
        String input = scanner.nextLine().trim();
        System.out.println();

        return input;
    }

    private LocalDate updateStartDateSubmenu(LocalDate current) {
        System.out.print("Enter new start date (yyyy-MM-dd) (empty = keep): ");
        String input = scanner.nextLine().trim();

        if(input.isEmpty()) {
            return current;
        }

        try {
            System.out.println();

            return LocalDate.parse(input);
        } catch(Exception e) {
            System.out.println(error("Invalid date format.\n"));
            return current;
        }
    }

    private LocalDate updateEndDateSubmenu(LocalDate current) {
        System.out.print("Enter new end date (yyyy-MM-dd) (empty = keep): ");
        String input = scanner.nextLine().trim();

        if(input.isEmpty()) {
            return current;
        }

        try {
            System.out.println();

            return LocalDate.parse(input);
        } catch(Exception e) {
            System.out.println(error("Invalid date format.\n"));
            return current;
        }
    }

    private void deleteProject() {
        printHeader("PROJECT MANAGEMENT > DELETE PROJECT");
        System.out.print("Enter project ID to delete (or leave empty to cancel): ");
        Integer projectId = readOptionalInt();

        if(projectId == null || !confirmAction("Are you sure you want to delete project with ID " + projectId + "?")) {
            System.out.println(error("Project deletion cancelled."));
            System.out.println();
            return;
        }

        if(projectService.deleteProject(projectId)) {
            System.out.println(success("Project deleted successfully."));
        }
        else {
            System.out.println(error("Failed to delete project. Project may not exist."));
        }
        System.out.println();
    }

    private void viewTasksByProject() {
        printHeader("PROJECT MANAGEMENT > VIEW TASKS BY PROJECT");
        System.out.print("Enter project ID to view tasks: ");
        int projectId = scanner.nextInt();
        scanner.nextLine();

        taskService.displayTasksByProject(projectId);
        waitForEnter();
    }
}
