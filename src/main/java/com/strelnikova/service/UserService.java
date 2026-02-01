package com.strelnikova.service;

import com.strelnikova.dao.UserDao;
import com.strelnikova.model.User;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
public class UserService {
    private final UserDao userDao;

    public UserService(UserDao userDao) {
        this.userDao = userDao;
    }

    public User createUser(String name, String email, Integer age) {
        validateUserData(name, email, age);

        if (userDao.existsByEmail(email)) {
            throw new IllegalArgumentException("Email already registered: " + email);
        }

        User user = new User(name, email, age);
        return userDao.save(user);
    }

    public Optional<User> getUserById(UUID id) {
        if (id == null) {
            throw new IllegalArgumentException("Invalid user ID");
        }
        return userDao.findById(id);
    }

    public List<User> getAllUsers() {
        return userDao.findAll();
    }

    public User updateUser(UUID id, String name, String email, Integer age) {
        validateUserData(name, email, age);

        User existingUser = userDao.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));

        if (!existingUser.getEmail().equals(email) && userDao.existsByEmail(email)) {
            throw new IllegalArgumentException("Email already in use: " + email);
        }

        existingUser.setName(name);
        existingUser.setEmail(email);
        existingUser.setAge(age);

        return userDao.update(existingUser);
    }

    public void deleteUser(UUID id) {
        userDao.delete(id);
    }

    private void validateUserData(String name, String email, Integer age) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty");
        }
        if (email == null || !email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            throw new IllegalArgumentException("Invalid email format");
        }
        if (age < 0 || age > 150) {
            throw new IllegalArgumentException("Age must be between 0 and 150");
        }
    }
}