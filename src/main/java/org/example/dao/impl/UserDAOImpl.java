package org.example.dao.impl;

import org.example.dao.UserDAO;
import org.example.model.User;
import org.example.config.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDAOImpl implements UserDAO {

    /**
     * Створює нового користувача в БД.
     * @param user Об'єкт користувача для створення.
     * @return Створений об'єкт користувача з призначеним id, або null у разі помилки.
     */
    @Override
    public User create(User user) {
        String sql = "INSERT INTO users (name) VALUES (?) RETURNING id";

        try(Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pStatement = conn.prepareStatement(sql)) {

            pStatement.setString(1, user.getName());

            ResultSet rs = pStatement.executeQuery();
            if(rs.next()) {
                user.setId(rs.getInt("id"));
                return user;
            }
        }
        catch(SQLException e) {
            System.err.println("Error creating user: " + e.getMessage());
        }

        return null;
    }

    /**
     * Отримує користувача за його id.
     * @param userId Ідентифікатор користувача.
     * @return Об'єкт користувача, або null, якщо користувача не знайдено.
     */
    @Override
    public User getById(int userId) {
        String sql = "SELECT * FROM users WHERE id = ?";

        try(Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pStatement = conn.prepareStatement(sql)) {

            pStatement.setInt(1, userId);

            ResultSet rs = pStatement.executeQuery();
            if(rs.next()) {
                return new User(
                        rs.getInt("id"),
                        rs.getString("name")
                );
            }
        }
        catch(SQLException e) {
            System.err.println("Error finding user: " + e.getMessage());
        }

        return null;
    }

    /**
     * Повертає список усіх користувачів.
     * @return Список об'єктів(користувачів).
     */
    @Override
    public List<User> findAll() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users ORDER BY id";

        try(Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pStatement = conn.prepareStatement(sql);
            ResultSet rs = pStatement.executeQuery()) {

            while(rs.next()) {
                users.add(new User(
                        rs.getInt("id"),
                        rs.getString("name")
                ));
            }
        }
        catch(SQLException e) {
            System.err.println("Error finding users list: " + e.getMessage());
        }

        return users;
    }

    /**
     * Оновлює інформацію про користувача.
     * @param user Об'єкт користувача з оновленою інформацією.
     * @return Оновлений об'єкт користувача, або null у разі помилки.
     */
    @Override
    public User update(User user) {
        String sql = "UPDATE users SET name = ? WHERE id = ?";

        try(Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pStatement = conn.prepareStatement(sql)) {

            pStatement.setString(1, user.getName());
            pStatement.setInt(2, user.getId());

            if(pStatement.executeUpdate() > 0) {
                return user;
            }
        }
        catch(SQLException e) {
            System.err.println("Error updating user: " + e.getMessage());
        }

        return null;
    }

    /**
     * Видаляє користувача за його id.
     * @param userId Ідентифікатор користувача для видалення.
     * @return true, якщо користувача успішно видалено, і false у разі помилки.
     */
    @Override
    public boolean delete(int userId) {
        String sql = "DELETE FROM users WHERE id = ?";

        try(Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pStatement = conn.prepareStatement(sql)) {

            pStatement.setInt(1, userId);

            if(pStatement.executeUpdate() > 0) {
                return true;
            }
        }
        catch(SQLException e) {
            System.err.println("Error deleting user: " + e.getMessage());
        }

        return false;
    }
}
