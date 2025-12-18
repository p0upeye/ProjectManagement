package org.example.model;

public class Task {
    private int id;
    private String title;
    private String description;
    private TaskStatus status;
    private int projectId;
    private Integer assignedTo;

    public Task() {}

    public Task(int id, String title, String description,
                TaskStatus status, int projectId, Integer assignedTo) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.status = status;
        this.projectId = projectId;
        this.assignedTo = assignedTo;
    }

    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }
    public String getTitle() {
        return title;
    }
    public void setTitle(String title) {
        this.title = title;
    }
    public String getDescription() {
        return description;
    }
    public void setDescription(String description) {
        this.description = description;
    }
    public TaskStatus getStatus() {
        return status;
    }
    public void setStatus(TaskStatus status) {
        this.status = status;
    }
    public int getProjectId() {
        return projectId;
    }
    public void setProjectId(int projectId) {
        this.projectId = projectId;
    }
    public Integer getAssignedTo() {
        return assignedTo;
    }
    public void setAssignedTo(Integer assignedTo) {
        this.assignedTo = assignedTo;
    }
    public boolean isAssigned() {
        return assignedTo != null;
    }

    @Override
    public String toString() {
        return "ID: " + id +
               ", Title: " + title +
               ", Description: " + description +
               ", Status: " + status +
               ", Project ID: " + projectId +
               ", Assigned To: " + (isAssigned() ? assignedTo : "[NOT ASSIGNED]");
    }

    public enum TaskStatus {
        TODO,
        IN_PROGRESS,
        COMPLETED
    }
}
