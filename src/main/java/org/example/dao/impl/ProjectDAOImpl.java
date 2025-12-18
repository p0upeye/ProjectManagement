package org.example.dao.impl;

import org.example.dao.ProjectDAO;
import org.example.model.Project;
import org.example.config.DatabaseConnection;

import java.sql.*;
import java.util.List;

public class ProjectDAOImpl implements ProjectDAO {

    /**
     * Створює новий проєкт у БД.
     * @param project Об'єкт проєкту для створення.
     * @return Створений об'єкт проєкту з призначеним id, або null у разі помилки.
     */
    @Override
    public Project create(Project project) {
        String sql = "INSERT INTO projects (name, description, start_date, end_date) VALUES (?, ?, ?, ?) RETURNING id";

        try(Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pStatement = conn.prepareStatement(sql)) {

            pStatement.setString(1, project.getName());
            pStatement.setString(2, project.getDescription());
            pStatement.setDate(3, Date.valueOf(project.getStartDate()));
            pStatement.setDate(4, Date.valueOf(project.getEndDate()));

            ResultSet rs = pStatement.executeQuery();
            if(rs.next()) {
                project.setId(rs.getInt("id"));
                return project;
            }
        }
        catch(SQLException e) {
            System.err.println("Error creating project: " + e.getMessage());
        }

        return null;
    }

    /**
     * Отримує проєкт за його id.
     * @param projectId Ідентифікатор проєкту.
     * @return Об'єкт проєкту, або null, якщо проєкт не знайдено.
     */
    @Override
    public Project getById(int projectId) {
        String sql = "SELECT * FROM projects WHERE id = ?";

        try(Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pStatement = conn.prepareStatement(sql)) {

            pStatement.setInt(1, projectId);

            ResultSet rs = pStatement.executeQuery();
            if(rs.next()) {
                return new Project(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("description"),
                        rs.getDate("start_date").toLocalDate(),
                        rs.getDate("end_date").toLocalDate()
                );
            }
        }
        catch(SQLException e) {
            System.err.println("Error finding project: " + e.getMessage());
        }

        return null;
    }

    /**
     * Повертає список усіх проєктів.
     * @return Список об'єктів(проєктів).
     */
    @Override
    public List<Project> findAll() {
        List<Project> projects = new java.util.ArrayList<>();
        String sql = "SELECT * FROM projects ORDER BY id";

        try(Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pStatement = conn.prepareStatement(sql);
            ResultSet rs = pStatement.executeQuery()) {

            while(rs.next()) {
                projects.add(new Project(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("description"),
                        rs.getDate("start_date").toLocalDate(),
                        rs.getDate("end_date").toLocalDate()
                ));
            }
        }
        catch(SQLException e) {
            System.err.println("Error finding projects: " + e.getMessage());
        }

        return projects;
    }

    /**
     * Оновлює інформацію про проєкт.
     * @param project Об'єкт проєкту з оновленою інформацією.
     * @return Оновлений об'єкт проєкту, або null у разі помилки.
     */
    @Override
    public Project update(Project project) {
        String sql = "UPDATE projects SET name = ?, description = ?, start_date = ?, end_date = ? WHERE id = ?";

        try(Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pStatement = conn.prepareStatement(sql)) {

            pStatement.setString(1, project.getName());
            pStatement.setString(2, project.getDescription());
            pStatement.setDate(3, Date.valueOf(project.getStartDate()));
            pStatement.setDate(4, Date.valueOf(project.getEndDate()));
            pStatement.setInt(5, project.getId());

            if(pStatement.executeUpdate() > 0) {
                return project;
            }
        }
        catch(SQLException e) {
            System.err.println("Error updating project: " + e.getMessage());
        }

        return null;
    }

    /**
     * Видаляє проєкт за його id.
     * @param projectId Ідентифікатор проєкту для видалення.
     * @return true, якщо проєкт успішно видалено, і false у разі помилки.
     */
    @Override
    public boolean delete(int projectId) {
        String sql = "DELETE FROM projects WHERE id = ?";

        try(Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pStatement = conn.prepareStatement(sql)) {

            pStatement.setInt(1, projectId);

            if(pStatement.executeUpdate() > 0) {
                return true;
            }
        }
        catch(SQLException e) {
            System.err.println("Error deleting project: " + e.getMessage());
        }

        return false;
    }
}
