package org.example.dao;

import org.example.model.Task;

import java.util.List;

public interface TaskDAO {
    Task create(Task task);
    Task getById(int taskId);
    List<Task> findAll();
    List<Task> findByProjectId(int projectId);
    List<Task> findByUserId(int userId);
    Task update(Task task);
    boolean delete(int taskId);
}
