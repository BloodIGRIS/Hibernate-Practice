package com.smarthospital.dao;

import com.smarthospital.entity.User;

import java.util.List;

public interface UserDAO {

    User save(User user);

    User update(User user);

    User findById(Long id);

    User findByUsername(String username);

    List<User> findAll();

    void delete(Long id);

    long count();

    long countByRole(String role);
}
