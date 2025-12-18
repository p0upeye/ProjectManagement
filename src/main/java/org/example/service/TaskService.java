package org.example.service;

import org.example.dao.TaskDAO;
import org.example.dao.impl.TaskDAOImpl;
import org.example.model.Task;

import java.util.List;

public class TaskService {
    private final TaskDAO taskDAO;
    private final ProjectService projectService;
    private final UserService userService;

    public TaskService() {
        this.taskDAO = new TaskDAOImpl();
        this.projectService = new ProjectService();
        this.userService = new UserService();
    }

    public Task createTask(String title, String description, Task.TaskStatus status, int projectId) {
        if(title == null || title.isEmpty()) {
            System.err.println("Title cannot be null or empty");
            return null;
        }
        if(projectService.getProjectById(projectId) == null) {
            System.err.println("Project not found with ID: " + projectId);
            return null;
        }

        Task task = new Task();
        task.setTitle(title.trim());
        task.setDescription(description != null ? description.trim() : "");
        task.setStatus(status != null ? status : Task.TaskStatus.TODO);
        task.setProjectId(projectId);
        task.setAssignedTo(null);

        return taskDAO.create(task);
    }

    public boolean assignTaskToUser(int taskId, int userId) {
        if(taskId <= 0) {
            System.err.println("Invalid task ID: " + taskId);
            return false;
        }
        if(userId <= 0) {
            System.err.println("Invalid user ID: " + userId);
            return false;
        }

        Task task = taskDAO.getById(taskId);
        if(task == null) {
            System.err.println("Task not found with ID: " + taskId);
            return false;
        }

        if(userService.getUserById(userId) == null) {
            System.err.println("User not found with ID: " + userId);
            return false;
        }

        task.setAssignedTo(userId);

        return taskDAO.update(task) != null;
    }

    public List<Task> getUnassignedTasks() {
        return taskDAO.findAll().stream()
                .filter(task -> task.getAssignedTo() == null)
                .toList();
    }

    public Task getTaskById(int taskId) {
        if(taskId <= 0) {
            System.err.println("Invalid task ID: " + taskId);
            return null;
        }

        return taskDAO.getById(taskId);
    }

    public List<Task> getTasksByProjectId(int projectId) {
        if(projectId <= 0) {
            System.err.println("Invalid project ID: " + projectId);
            return null;
        }

        return taskDAO.findByProjectId(projectId);
    }

    public List<Task> getTasksByUserId(int userId) {
        if(userId <= 0) {
            System.err.println("Invalid user ID: " + userId);
            return null;
        }

        return taskDAO.findByUserId(userId);
    }

    public Task updateTask(int taskId, String newTitle, String newDescription,
                           Task.TaskStatus newStatus, Integer newProjectId, Integer newAssignedTo) {
        if(taskId <= 0) {
            System.err.println("Invalid task ID: " + taskId);
            return null;
        }

        Task task = taskDAO.getById(taskId);
        if(task == null) {
            System.err.println("Task not found with ID: " + taskId);
            return null;
        }

        if(newTitle != null && !newTitle.trim().isEmpty()) {
            task.setTitle(newTitle.trim());
        }

        if(newDescription != null && !newDescription.trim().isEmpty()) {
            task.setDescription(newDescription.trim());
        }

        if(newStatus != null) {
            task.setStatus(newStatus);
        }

        if(newProjectId != null && projectService.getProjectById(newProjectId) != null) {
            task.setProjectId(newProjectId);
        }

        Integer currentAssigned = task.getAssignedTo();

        if(newAssignedTo == null && currentAssigned != null) {
            task.setAssignedTo(null);
        }
        else if(newAssignedTo != null && currentAssigned == null) {
            task.setAssignedTo(newAssignedTo);
        }
        else if(newAssignedTo != null && !newAssignedTo.equals(currentAssigned)) {
            task.setAssignedTo(newAssignedTo);
        }

        return taskDAO.update(task);
    }

    public boolean deleteTask(int taskId) {
        if(taskId <= 0) {
            System.err.println("Invalid task ID: " + taskId);
            return false;
        }

        return taskDAO.delete(taskId);
    }

    public void displayAllTasks() {
        List<Task> tasks = taskDAO.findAll();

        if(tasks.isEmpty()) {
            System.out.println("No tasks found.");
            return;
        }

        for(Task task : tasks) {
            System.out.println(task);
        }
    }

    public void displayUnassignedTasks() {
        List<Task> unassigned = getUnassignedTasks();

        if(unassigned.isEmpty()) {
            System.out.println("No unassigned tasks found.");
            return;
        }

        System.out.println("Unassigned tasks:");
        for(Task task : unassigned) {
            System.out.println(task);
        }
    }

    public void displayTasksByUser(int userId) {
        List<Task> tasks = getTasksByUserId(userId);

        if(tasks == null || tasks.isEmpty()) {
            System.out.println("No tasks found for user ID: " + userId);
            return;
        }

        System.out.println("Tasks for User ID " + userId + ":");
        for(Task task : tasks) {
            System.out.println(task);
        }
    }

    public void displayTasksByProject(int projectId) {
        List<Task> tasks = getTasksByProjectId(projectId);

        if(tasks == null || tasks.isEmpty()) {
            System.out.println("No tasks found for project ID: " + projectId);
            return;
        }

        for(Task task : tasks) {
            System.out.println(task);
        }
    }
}
