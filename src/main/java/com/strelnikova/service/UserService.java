package com.strelnikova.service;

import com.strelnikova.dao.UserDao;
import com.strelnikova.model.User;
import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.UUID;

@Slf4j
public class UserService {
    private final UserDao userDao;
    private static final String USER_NOT_FOUND = "User not found with id: %s";
    private static final String EMAIL_IN_USE = "Email already in use: %s";
    private static final String INVALID_EMAIL = "Invalid email format: %s";
    private static final String INVALID_AGE = "Age must be between 0 and 150, got: %d";
    private static final String NAME_EMPTY = "Name cannot be empty";

    public UserService(UserDao userDao) {
        this.userDao = userDao;
    }

    public User createUser(String name, String email, Integer age) {
        validateUserData(name, email, age);

        if (userDao.existsByEmail(email)) {
            throw new IllegalArgumentException(String.format(EMAIL_IN_USE, email));
        }

        User user = new User(name, email, age);
        return userDao.save(user);
    }

    public User getUserById(UUID id) {
        if (id == null) {
            throw new IllegalArgumentException("Invalid user ID");
        }
        return userDao.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(String.format(USER_NOT_FOUND,id)));
    }

    public List<User> getAllUsers() {
        return userDao.findAll();
    }

    public User updateUser(UUID id, String name, String email, Integer age) {
        validateUserData(name, email, age);

        User existingUser = userDao.findById(id)
                .orElseThrow(() -> new RuntimeException(String.format(USER_NOT_FOUND,id)));

        if (!existingUser.getEmail().equals(email) && userDao.existsByEmail(email)) {
            throw new IllegalArgumentException(String.format(EMAIL_IN_USE, email));
        }

        existingUser.setName(name);
        existingUser.setEmail(email);
        existingUser.setAge(age);

        return userDao.update(existingUser);
    }

    public void deleteUser(UUID id) {
        if (!userDao.findById(id).isPresent()) {
            throw new RuntimeException(String.format(USER_NOT_FOUND, id));
        }
        userDao.delete(id);
    }

    private void validateUserData(String name, String email, Integer age) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException(String.format(NAME_EMPTY));
        }
        if (email == null || !email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            throw new IllegalArgumentException(String.format(INVALID_EMAIL, email));
        }
        if (age < 0 || age > 150) {
            throw new IllegalArgumentException(String.format(INVALID_AGE, age));
        }
    }
}