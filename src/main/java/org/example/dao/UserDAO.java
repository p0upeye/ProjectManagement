package org.example.dao;

import org.example.model.User;

import java.util.List;

public interface UserDAO {
    User create(User user);
    User getById(int userId);
    List<User> findAll();
    User update(User user);
    boolean delete(int userId);
}
