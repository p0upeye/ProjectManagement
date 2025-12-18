package org.example.service;

import org.example.dao.UserDAO;
import org.example.dao.impl.UserDAOImpl;
import org.example.model.User;

import java.util.List;

public class UserService {
    private final UserDAO userDAO;

    public UserService() {
        this.userDAO = new UserDAOImpl();
    }

    public User createUser(String name) {
        if(name == null || name.isEmpty()) {
            System.err.println("Name cannot be null or empty");
            return null;
        }

        User user = new User();
        user.setName(name.trim());

        return userDAO.create(user);
    }

    public User getUserById(int userId) {
        if(userId <= 0) {
            System.err.println("Invalid user ID: " + userId);
            return null;
        }

        return userDAO.getById(userId);
    }

    public User updateUser(int userId, String newName) {
        if(userId <= 0) {
            System.err.println("Invalid user ID: " + userId);
            return null;
        }
        if(newName == null || newName.isEmpty()) {
            System.err.println("New name cannot be null or empty");
            return null;
        }

        User user = userDAO.getById(userId);
        if(user == null) {
            System.err.println("User not found with ID: " + userId);
            return null;
        }

        user.setName(newName.trim());

        return userDAO.update(user);
    }

    public boolean deleteUser(int userId) {
        if(userId <= 0) {
            System.err.println("Invalid user ID: " + userId);
            return false;
        }

        return userDAO.delete(userId);
    }

    public void displayAllUsers() {
        List<User> users = userDAO.findAll();

        if(users.isEmpty()) {
            System.out.println("No users found.");
            return;
        }

        for(User user : users) {
            System.out.println(user);
        }
    }
}
