package com.smarthospital.service;

import com.smarthospital.dao.UserDAO;
import com.smarthospital.daoimpl.UserDAOImpl;
import com.smarthospital.entity.User;

import java.util.List;
import java.util.Set;

/**
 * Staff account management used by the admin "Users" screen.
 */
public class UserService {

    private static final Set<String> ROLES = Set.of("ADMIN", "DOCTOR", "RECEPTIONIST");

    private final UserDAO userDAO = new UserDAOImpl();

    public List<User> getAllUsers() {
        return userDAO.findAll();
    }

    public User getUser(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("User id is missing.");
        }
        User user = userDAO.findById(id);
        if (user == null) {
            throw new IllegalArgumentException("User not found.");
        }
        return user;
    }

    public User createUser(String username, String password, String fullName, String email, String role, boolean active) {
        validateCommon(username, fullName, email, role);
        if (password == null || password.length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters long.");
        }
        if (userDAO.findByUsername(username.trim()) != null) {
            throw new IllegalArgumentException("Username '" + username.trim() + "' is already in use.");
        }
        User user = new User();
        user.setUsername(username.trim());
        user.setPassword(password);
        user.setFullName(fullName.trim());
        user.setEmail(email == null || email.isBlank() ? null : email.trim());
        user.setRole(role);
        user.setActive(active);
        return userDAO.save(user);
    }

    public User updateUser(Long id, String username, String fullName, String email, String role,
                           boolean active, String newPassword) {
        validateCommon(username, fullName, email, role);
        User existing = getUser(id);
        User sameName = userDAO.findByUsername(username.trim());
        if (sameName != null && !sameName.getId().equals(id)) {
            throw new IllegalArgumentException("Username '" + username.trim() + "' is already in use.");
        }
        if ("ADMIN".equals(existing.getRole()) && !"ADMIN".equals(role)) {
            long admins = userDAO.countByRole("ADMIN");
            if (admins <= 1) {
                throw new IllegalStateException("At least one administrator account must remain.");
            }
        }
        User update = new User();
        update.setId(id);
        update.setUsername(username.trim());
        update.setFullName(fullName.trim());
        update.setEmail(email == null || email.isBlank() ? null : email.trim());
        update.setRole(role);
        update.setActive(active);
        if (newPassword != null && !newPassword.isBlank()) {
            if (newPassword.length() < 6) {
                throw new IllegalArgumentException("New password must be at least 6 characters long.");
            }
            update.setPassword(newPassword);
        }
        return userDAO.update(update);
    }

    public void deleteUser(Long id, Long currentUserId) {
        User user = getUser(id);
        if (currentUserId != null && currentUserId.equals(id)) {
            throw new IllegalStateException("You cannot delete the account you are logged in with.");
        }
        if ("ADMIN".equals(user.getRole()) && userDAO.countByRole("ADMIN") <= 1) {
            throw new IllegalStateException("The last administrator account cannot be deleted.");
        }
        userDAO.delete(id);
    }

    private void validateCommon(String username, String fullName, String email, String role) {
        if (username == null || !username.trim().matches("^[A-Za-z0-9_.]{3,30}$")) {
            throw new IllegalArgumentException(
                    "Username must be 3-30 characters and contain only letters, numbers, dot or underscore.");
        }
        if (fullName == null || fullName.trim().length() < 3) {
            throw new IllegalArgumentException("Full name is required (at least 3 characters).");
        }
        if (!ROLES.contains(role)) {
            throw new IllegalArgumentException("Please choose a valid role.");
        }
        if (email != null && !email.isBlank() && !email.trim().matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            throw new IllegalArgumentException("Please enter a valid email address.");
        }
    }
}
