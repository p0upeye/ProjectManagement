package org.example.dao.impl;

import org.example.dao.TaskDAO;
import org.example.model.Task;
import org.example.config.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TaskDAOImpl implements TaskDAO {

    /**
     * Створює нове завдання в БД.
     * @param task Об'єкт завдання для створення.
     * @return Створений об'єкт завдання з призначеним id, або null у разі помилки.
     */
    @Override
    public Task create(Task task) {
        String sql = "INSERT INTO tasks (title, description, status, project_id, assigned_to) " +
                "VALUES (?, ?, ?, ?, ?) RETURNING id";

        try(Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pStatement = conn.prepareStatement(sql)) {

            pStatement.setString(1, task.getTitle());
            pStatement.setString(2, task.getDescription());
            pStatement.setString(3, task.getStatus().toString());
            pStatement.setInt(4, task.getProjectId());

            if(task.getAssignedTo() != null && task.getAssignedTo() > 0) {
                pStatement.setInt(5, task.getAssignedTo());
            } else {
                pStatement.setNull(5, Types.INTEGER);
            }

            ResultSet rs = pStatement.executeQuery();
            if(rs.next()) {
                task.setId(rs.getInt("id"));
                return task;
            }
        }
        catch(SQLException e) {
            System.err.println("Error creating task: " + e.getMessage());
        }

        return null;
    }

    /**
     * Отримує завдання за його id.
     * @param taskId Ідентифікатор завдання.
     * @return Об'єкт завдання, або null, якщо завдання не знайдено.
     */
    @Override
    public Task getById(int taskId) {
        String sql = "SELECT * FROM tasks WHERE id = ?";

        try(Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pStatement = conn.prepareStatement(sql)) {

            pStatement.setInt(1, taskId);

            ResultSet rs = pStatement.executeQuery();
            if(rs.next()) {
                return new Task(
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("description"),
                        Task.TaskStatus.valueOf(rs.getString("status")),
                        rs.getInt("project_id"),
                        rs.getObject("assigned_to", Integer.class)
                );
            }
        }
        catch(SQLException e) {
            System.err.println("Error finding task: " + e.getMessage());
        }

        return null;
    }

    /**
     * Повертає список усіх завдань.
     * @return Список об'єктів(завдань).
     */
    @Override
    public List<Task> findAll() {
        List<Task> tasks = new ArrayList<>();
        String sql = "SELECT * FROM tasks ORDER BY id";

        try(Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pStatement = conn.prepareStatement(sql);

            ResultSet rs = pStatement.executeQuery()) {
            while(rs.next()) {
                tasks.add(new Task(
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("description"),
                        Task.TaskStatus.valueOf(rs.getString("status")),
                        rs.getInt("project_id"),
                        rs.getObject("assigned_to", Integer.class)
                ));
            }
        }
        catch(SQLException e) {
            System.err.println("Error finding tasks: " + e.getMessage());
        }

        return tasks;
    }

    /**
     * Знаходить завдання за id проєкта.
     * @param projectId Ідентифікатор проєкту.
     * @return Список завдань, пов'язаних з вказаним проєктом.
     */
    @Override
    public List<Task> findByProjectId(int projectId) {
        List<Task> tasks = new ArrayList<>();
        String sql = "SELECT * FROM tasks WHERE project_id = ? ORDER BY id";

        try(Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pStatement = conn.prepareStatement(sql)) {

            pStatement.setInt(1, projectId);

            ResultSet rs = pStatement.executeQuery();
            while(rs.next()) {
                tasks.add(new Task(
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("description"),
                        Task.TaskStatus.valueOf(rs.getString("status")),
                        rs.getInt("project_id"),
                        rs.getObject("assigned_to", Integer.class)
                ));
            }
        }
        catch(SQLException e) {
            System.err.println("Error finding tasks by project ID: " + e.getMessage());
        }

        return tasks;
    }


    @Override
    public List<Task> findByUserId(int userId) {
        List<Task> tasks = new ArrayList<>();
        String sql = "SELECT * FROM tasks WHERE assigned_to = ? ORDER BY id";

        try(Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pStatement = conn.prepareStatement(sql)) {

            pStatement.setInt(1, userId);

            ResultSet rs = pStatement.executeQuery();
            while(rs.next()) {
                tasks.add(new Task(
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("description"),
                        Task.TaskStatus.valueOf(rs.getString("status")),
                        rs.getInt("project_id"),
                        rs.getObject("assigned_to", Integer.class)
                ));
            }
        }
        catch(SQLException e) {
            System.err.println("Error finding tasks by user ID: " + e.getMessage());
        }

        return tasks;
    }

    /**
     * Оновлює інформацію про завдання.
     * @param task Об'єкт завдання з оновленою інформацією.
     * @return Оновлений об'єкт завдання, або null у разі помилки.
     */
    @Override
    public Task update(Task task) {
        String sql = "UPDATE tasks SET title = ?, description = ?, status = ?, " +
                "project_id = ?, assigned_to = ? WHERE id = ?";

        try(Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pStatement = conn.prepareStatement(sql)) {

            pStatement.setString(1, task.getTitle());
            pStatement.setString(2, task.getDescription());
            pStatement.setString(3, task.getStatus().toString());
            pStatement.setInt(4, task.getProjectId());

            if(task.getAssignedTo() != null && task.getAssignedTo() > 0) {
                pStatement.setInt(5, task.getAssignedTo());
            } else {
                pStatement.setNull(5, Types.INTEGER);
            }
            pStatement.setInt(6, task.getId());

            if(pStatement.executeUpdate() > 0) {
                return task;
            }
        }
        catch(SQLException e) {
            System.err.println("Error updating task: " + e.getMessage());
        }

        return null;
    }

    /**
     * Видаляє завдання за його id.
     * @param taskId Ідентифікатор завдання для видалення.
     * @return true, якщо завдання успішно видалено, і false у разі помилки.
     */
    @Override
    public boolean delete(int taskId) {
        String sql = "DELETE FROM tasks WHERE id = ?";

        try(Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pStatement = conn.prepareStatement(sql)) {

            pStatement.setInt(1, taskId);

            if(pStatement.executeUpdate() > 0) {
                return true;
            }
        }
        catch(SQLException e) {
            System.err.println("Error deleting task: " + e.getMessage());
        }

        return false;
    }
}
