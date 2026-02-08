package com.strelnikova.dao;

import com.strelnikova.model.User;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserDao {

    User save(User user);

    Optional<User> findById(UUID id);

    List<User> findAll();

    User update(User user);

    void delete(UUID id);

    boolean existsByEmail(String email);
}
