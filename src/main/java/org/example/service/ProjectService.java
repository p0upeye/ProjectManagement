package org.example.service;

import org.example.dao.ProjectDAO;
import org.example.dao.impl.ProjectDAOImpl;
import org.example.model.Project;

import java.time.LocalDate;
import java.util.List;

public class ProjectService {
    private final ProjectDAO projectDAO;

    public ProjectService() {
        this.projectDAO = new ProjectDAOImpl();
    }

    public Project createProject(String name, String description, LocalDate startDate, LocalDate endDate) {
        if(name == null || name.trim().isEmpty()) {
            System.err.println("Project name cannot be null or empty");
            return null;
        }
        if(startDate == null || endDate == null || endDate.isBefore(startDate)) {
            System.err.println("Invalid project dates");
            return null;
        }

        Project project = new Project();
        project.setName(name.trim());
        project.setDescription(description != null ? description.trim() : "");
        project.setStartDate(startDate);
        project.setEndDate(endDate);

        return projectDAO.create(project);
    }

    public Project getProjectById(int projectId) {
        if(projectId <= 0) {
            System.err.println("Invalid project ID: " + projectId);
            return null;
        }

        return projectDAO.getById(projectId);
    }

    public Project updateProject(int projectId, String newName, String newDescription, LocalDate newStartDate, LocalDate newEndDate) {
        if(projectId <= 0) {
            System.err.println("Invalid project ID: " + projectId);
            return null;
        }

        Project project = projectDAO.getById(projectId);
        if(project == null) {
            System.err.println("Project not found with ID: " + projectId);
            return null;
        }

        if(newName != null && !newName.trim().isEmpty()) {
            project.setName(newName.trim());
        }

        if(newDescription != null && !newDescription.trim().isEmpty()) {
            project.setDescription(newDescription.trim());
        }

        if(newStartDate != null) {
            project.setStartDate(newStartDate);
        }

        if(newEndDate != null) {
            project.setEndDate(newEndDate);
        }

        return projectDAO.update(project);
    }

    public boolean deleteProject(int projectId) {
        if(projectId <= 0) {
            System.err.println("Invalid project ID: " + projectId);
            return false;
        }

        return projectDAO.delete(projectId);
    }

    public void displayAllProjects() {
        List<Project> projects = projectDAO.findAll();

        if(projects.isEmpty()) {
            System.out.println("No projects found.");
            return;
        }

        for(Project project : projects) {
            System.out.println(project);
        }
    }
}
