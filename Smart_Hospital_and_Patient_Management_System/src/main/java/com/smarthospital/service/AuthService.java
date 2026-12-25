package com.smarthospital.service;

import com.smarthospital.dao.UserDAO;
import com.smarthospital.daoimpl.UserDAOImpl;
import com.smarthospital.dto.LoginRequest;
import com.smarthospital.entity.User;

import java.util.regex.Pattern;

/**
 * Handles login and self-registration of staff accounts.
 */
public class AuthService {

    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[A-Za-z0-9_.]{3,30}$");

    private final UserDAO userDAO = new UserDAOImpl();

    public User authenticate(LoginRequest request) {
        if (request == null || !request.isValid()) {
            throw new IllegalArgumentException("Please enter both username and password.");
        }
        return authenticate(request.getUsername().trim(), request.getPassword());
    }

    public User authenticate(String username, String password) {
        if (username == null || username.isBlank() || password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Please enter both username and password.");
        }
        User user = userDAO.findByUsername(username.trim());
        if (user == null || user.getPassword() == null || !user.getPassword().equals(password)) {
            throw new IllegalArgumentException("Invalid username or password.");
        }
        if (!user.isActive()) {
            throw new IllegalStateException("This account has been disabled. Please contact the administrator.");
        }
        return user;
    }

    /**
     * Self registration always creates a receptionist account. Admin can change roles later.
     */
    public User register(String username, String password, String confirmPassword, String fullName, String email) {
        if (username == null || !USERNAME_PATTERN.matcher(username.trim()).matches()) {
            throw new IllegalArgumentException(
                    "Username must be 3-30 characters and contain only letters, numbers, dot or underscore.");
        }
        if (fullName == null || fullName.trim().length() < 3) {
            throw new IllegalArgumentException("Please enter your full name.");
        }
        if (password == null || password.length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters long.");
        }
        if (!password.equals(confirmPassword)) {
            throw new IllegalArgumentException("Password and confirm password do not match.");
        }
        if (email != null && !email.isBlank() && !email.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            throw new IllegalArgumentException("Please enter a valid email address.");
        }
        if (userDAO.findByUsername(username.trim()) != null) {
            throw new IllegalArgumentException("That username is already taken.");
        }
        User user = new User();
        user.setUsername(username.trim());
        user.setPassword(password);
        user.setFullName(fullName.trim());
        user.setEmail(email == null ? null : email.trim());
        user.setRole("RECEPTIONIST");
        user.setActive(true);
        return userDAO.save(user);
    }
}
