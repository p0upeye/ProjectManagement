package org.example.ui.menu;

import org.example.model.Task;
import org.example.service.ProjectService;
import org.example.service.TaskService;
import org.example.service.UserService;

import java.util.Scanner;

import static org.example.ui.TextFormatter.*;

public class TaskMenu extends BaseMenu {
    private final TaskService taskService;
    private final UserService userService;
    private final ProjectService projectService;

    public TaskMenu(Scanner scanner, TaskService taskService,
                    UserService userService, ProjectService projectService) {
        super(scanner);
        this.taskService = taskService;
        this.userService = userService;
        this.projectService = projectService;
    }

    @Override
    public void show() {
        boolean backToMain = false;

        while(!backToMain) {
            printHeader("TASK MANAGEMENT");
            System.out.println("[KEY] ACTION");
            System.out.println("[ 1 ] Create Task");
            System.out.println("[ 2 ] View Tasks");
            System.out.println("[ 3 ] Update Task");
            System.out.println("[ 4 ] Delete Task");
            System.out.println("[ 0 ] Back to Main Menu");

            System.out.print("\n[terminal] task> ");
            int choice = scanner.nextInt();
            scanner.nextLine();

            System.out.println();

            switch(choice) {
                case 1 -> createTask();
                case 2 -> viewTasks();
                case 3 -> updateTask();
                case 4 -> deleteTask();
                case 0 -> backToMain = true;
                default -> System.out.println(error("Invalid choice. Please try again.\n"));
            }
        }
    }

    private void createTask() {
        printHeader("TASK MANAGEMENT > CREATE TASK");
        System.out.print("Enter task title: ");
        String title = scanner.nextLine().trim();

        System.out.print("Enter task description: ");
        String description = scanner.nextLine().trim();

        printHeader(printColored("Select status:", Colors.BLUE));
        System.out.println("[KEY] STATUS");
        for(Task.TaskStatus status : Task.TaskStatus.values()) {
            System.out.println("[ " + (status.ordinal() + 1) + " ] " + status);
        }

        System.out.print("\nYour choice: ");
        int choice = scanner.nextInt();
        scanner.nextLine();

        Task.TaskStatus status;
        switch(choice) {
            case 1 -> status = Task.TaskStatus.TODO;
            case 2 -> status = Task.TaskStatus.IN_PROGRESS;
            case 3 -> status = Task.TaskStatus.COMPLETED;
            default -> {
                System.out.println(info("Invalid choice. Defaulting to 'TODO'."));
                status = Task.TaskStatus.TODO;
            }
        }

        System.out.print("Enter project ID: ");
        int projectId = scanner.nextInt();
        scanner.nextLine();

        System.out.print("Enter user ID to assign (empty = unassigned): ");
        String assignedToInput = scanner.nextLine().trim();

        Task task = taskService.createTask(title, description, status, projectId);
        if(task != null) {
            System.out.println(success("Task created successfully with ID: " + task.getId()));

            if(!assignedToInput.isEmpty()) {
                try {
                    int userId = Integer.parseInt(assignedToInput);

                    if(taskService.assignTaskToUser(task.getId(), userId)) {
                        System.out.println(success("Task assigned successfully to user ID: " + userId));
                    } else {
                        System.out.println(error("Failed to assign task. Task created but unassigned."));
                    }
                }
                catch(NumberFormatException e) {
                    System.out.println(error("Invalid user ID format. Task created but unassigned."));
                }
            } else {
                System.out.println(info("Task created without assignment."));
            }
        }
        System.out.println();
    }

    private void viewTasks() {
        boolean backToTaskMenu = false;

        while(!backToTaskMenu) {
            printHeader("TASK MANAGEMENT > VIEW TASKS");
            System.out.println("[KEY] FILTER");
            System.out.println("[ 1 ] All Tasks");
            System.out.println("[ 2 ] Unassigned Tasks");
            System.out.println("[ 3 ] Tasks by User");
            System.out.println("[ 4 ] Tasks by Project");
            System.out.println("[ 0 ] Back to Task Management");

            System.out.print("\n[terminal] task/view> ");
            int choice = scanner.nextInt();
            scanner.nextLine();

            System.out.println();

            switch(choice) {
                case 1 -> viewAllTasksSubmenu();
                case 2 -> viewUnassignedTasksSubmenu();
                case 3 -> viewTasksByUserSubmenu();
                case 4 -> viewTasksByProjectSubmenu();
                case 0 -> backToTaskMenu = true;
                default -> System.out.println(error("Invalid choice. Please try again.\n"));
            }
        }
    }
    private void viewAllTasksSubmenu() {
        printHeader("... > VIEW TASKS > ALL TASKS");
        taskService.displayAllTasks();
        waitForEnter();
    }
    private void viewUnassignedTasksSubmenu() {
        printHeader("... > VIEW TASKS > UNASSIGNED TASKS");
        taskService.displayUnassignedTasks();
        waitForEnter();
    }
    private void viewTasksByUserSubmenu() {
        printHeader("... > VIEW TASKS > BY USER");
        System.out.print("Enter user ID: ");
        int userId = scanner.nextInt();
        scanner.nextLine();

        System.out.println();

        taskService.displayTasksByUser(userId);
        waitForEnter();
    }
    private void viewTasksByProjectSubmenu() {
        printHeader("... > VIEW TASKS > BY PROJECT");
        System.out.print("Enter project ID: ");
        int projectId = scanner.nextInt();
        scanner.nextLine();

        System.out.println();

        taskService.displayTasksByProject(projectId);
        waitForEnter();
    }

    private void updateTask() {
        printHeader("TASK MANAGEMENT > UPDATE TASK");
        System.out.print("Enter task ID to update: ");
        int taskId = scanner.nextInt();
        scanner.nextLine();

        Task task = taskService.getTaskById(taskId);
        if(task == null) {
            System.out.println(error("Task not found.\n"));
            return;
        }

        String newTitle = null;
        String newDescription = null;
        Task.TaskStatus newStatus = null;
        Integer newProjectId = null;
        Integer newAssignedTo = null;

        boolean running = true;
        while(running) {
            System.out.printf(bold(printColored("Current values:\n", Colors.BLUE)) +
                    """
                    Title       | %s
                    Description | %s
                    Status      | %s
                    Project ID  | %s
                    Assigned to | %s
                    %n""",
                    newTitle != null ? newTitle : task.getTitle(),
                    newDescription != null ? newDescription : task.getDescription(),
                    newStatus != null ? newStatus : task.getStatus(),
                    newProjectId != null ? newProjectId : task.getProjectId(),
                    newAssignedTo != null ? newAssignedTo : (task.getAssignedTo() != null ? task.getAssignedTo() : "—")
                    );
            System.out.println("""
                    Choose field to update:
                    [ 1 ] Title
                    [ 2 ] Description
                    [ 3 ] Status
                    [ 4 ] Project ID
                    [ 5 ] Assigned to
                    [ 0 ] Save & exit
                    """);

            System.out.print("Your choice: ");
            String choice = scanner.nextLine().trim();

            switch(choice) {
                case "1" -> newTitle = updateTitleSubmenu(newTitle);
                case "2" -> newDescription = updateDescriptionSubmenu();
                case "3" -> newStatus = updateStatusSubmenu(newStatus);
                case "4" -> newProjectId = updateProjectIdSubmenu();
                case "5" -> newAssignedTo = updateAssignedUserSubmenu(task);
                case "0" -> running = false;
                default -> System.out.println(error("Invalid option.\n"));
            }
        }

        Task updated = taskService.updateTask(
                taskId,
                newTitle,
                newDescription,
                newStatus,
                newProjectId,
                newAssignedTo
        );

        if(updated != null) {
            System.out.println(success("Task updated successfully."));
        }
        System.out.println();
    }
    private String updateTitleSubmenu(String current) {
        System.out.print("Enter new title (empty = keep): ");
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
    private Task.TaskStatus updateStatusSubmenu(Task.TaskStatus current) {
        printHeader(printColored("Select status:", Colors.BLUE));

        Task.TaskStatus[] statuses = Task.TaskStatus.values();
        for(int i = 0; i < statuses.length; i++) {
            System.out.println("[ " + (i + 1) + " ] " + statuses[i]);
        }

        System.out.print("\nYour choice (empty = keep): ");
        String input = scanner.nextLine().trim();

        if(input.isEmpty()) {
            System.out.println();
            return current;
        }

        try {
            int choice = Integer.parseInt(input);

            if(choice < 1 || choice > statuses.length) {
                System.out.println(error("Invalid status number.\n"));
                return current;
            }

            System.out.println();
            return statuses[choice - 1];

        }
        catch(NumberFormatException e) {
            System.out.println(error("Please enter a number.\n"));
            return current;
        }
    }
    private Integer updateProjectIdSubmenu() {
        System.out.print("Enter new project ID (empty = keep): ");
        String input = scanner.nextLine().trim();

        if(input.isEmpty()) {
            System.out.println();
            return null;
        }

        try {
            int projectId = Integer.parseInt(input);

            if(projectService.getProjectById(projectId) == null) {
                System.out.println(error("Project not found with ID: " + projectId));
                System.out.println();
                return null;
            }

            System.out.println();
            return projectId;
        } catch(NumberFormatException e) {
            System.out.println(error("Invalid project ID.\n"));
            return null;
        }
    }
    private Integer updateAssignedUserSubmenu(Task task) {
        System.out.print("Enter user ID (0/null = unassign, empty = keep): ");
        String input = scanner.nextLine().trim();

        if(input.isEmpty()) {
            System.out.println();
            return task.getAssignedTo();
        }

        if(input.equals("0") || input.equals("null".trim())) {
            System.out.println(info("Task will be unassigned."));
            System.out.println();
            return null;
        }

        try {
            int userId = Integer.parseInt(input);

            if(userService.getUserById(userId) == null) {
                System.out.println(error("User not found with ID: " + userId));
                System.out.println();
                return task.getAssignedTo();
            }

            System.out.println();
            return userId;
        } catch(NumberFormatException e) {
            System.out.println(error("Invalid user ID.\n"));
            return null;
        }
    }

    private void deleteTask() {
        printHeader("TASK MANAGEMENT > DELETE TASK");
        System.out.print("Enter task ID to delete (or leave empty to cancel): ");
        Integer taskId = readOptionalInt();

        if(taskId == null || !confirmAction("Are you sure you want to delete task with ID " + taskId + "?")) {
            System.out.println(error("Task deletion cancelled."));
            System.out.println();
            return;
        }

        if(taskService.deleteTask(taskId)) {
            System.out.println(success("Task deleted successfully."));
        } else {
            System.out.println(error("Failed to delete task."));
        }
        System.out.println();
    }
}
