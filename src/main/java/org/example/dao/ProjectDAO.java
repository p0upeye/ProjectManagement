package org.example.dao;

import org.example.model.Project;

import java.util.List;

public interface ProjectDAO {
    Project create(Project project);
    Project getById(int projectId);
    List<Project> findAll();
    Project update(Project project);
    boolean delete(int projectId);
}
