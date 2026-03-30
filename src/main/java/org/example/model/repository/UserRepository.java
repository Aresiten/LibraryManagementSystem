package org.example.model.repository;

import org.example.model.entity.User;

import java.util.List;
import java.util.Optional;

public interface UserRepository {

    void save(User user);
    void update(User user);
    void delete(int id);
    Optional<User> findById(int id);
    Optional<User> findByUsername(String username);
    List<User> findAll();
}
