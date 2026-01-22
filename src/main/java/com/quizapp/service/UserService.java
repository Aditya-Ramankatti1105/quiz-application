package com.quizapp.service;

import com.quizapp.model.User;
import com.quizapp.util.PasswordUtil;
import com.quizapp.util.ValidationUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static com.quizapp.database.DatabaseConnection.getConnection;

/**
 * Service class for user authentication and management operations.
 */
public class UserService {
    private static final Logger logger = LoggerFactory.getLogger(UserService.class);

    /**
     * Register a new user
     */
    public boolean registerUser(String username, String email, String password) {
        // Validate inputs
        if (!ValidationUtil.isValidUsername(username)) {
            logger.warn("Invalid username format: {}", username);
            return false;
        }
        if (!ValidationUtil.isValidEmail(email)) {
            logger.warn("Invalid email format: {}", email);
            return false;
        }
        if (!PasswordUtil.isStrongPassword(password)) {
            logger.warn("Weak password provided");
            return false;
        }

        // Hash password (BCrypt includes salt in the hash)
        String passwordHash = PasswordUtil.hashPassword(password);

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                 "INSERT INTO users (username, email, password_hash, password_salt, is_admin) VALUES (?, ?, ?, ?, ?)")) {

            stmt.setString(1, username);
            stmt.setString(2, email);
            stmt.setString(3, passwordHash);
            stmt.setString(4, ""); // BCrypt doesn't need separate salt
            stmt.setBoolean(5, false);

            stmt.executeUpdate();
            logger.info("User registered successfully: {}", username);
            return true;

        } catch (SQLException e) {
            if (e.getMessage().contains("UNIQUE constraint failed")) {
                logger.warn("Username or email already exists: {}", username);
            } else {
                logger.error("Error registering user: {}", username, e);
            }
            return false;
        }
    }

    /**
     * Authenticate user with username and password
     */
    public User loginUser(String username, String password) {
        if (ValidationUtil.isEmpty(username) || ValidationUtil.isEmpty(password)) {
            logger.warn("Empty username or password provided");
            return null;
        }

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                 "SELECT * FROM users WHERE username = ?")) {

            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String storedHash = rs.getString("password_hash");
                if (PasswordUtil.verifyPassword(password, storedHash)) {
                    // Extract all data before calling other methods
                    int userId = rs.getInt("user_id");
                    String email = rs.getString("email");
                    String passwordSalt = rs.getString("password_salt");
                    boolean isAdmin = rs.getBoolean("is_admin");
                    
                    // Update last login
                    updateLastLogin(userId);

                    User user = new User(
                        userId,
                        username,
                        email,
                        storedHash,
                        passwordSalt,
                        isAdmin
                    );

                    logger.info("User logged in successfully: {}", username);
                    return user;
                } else {
                    logger.warn("Invalid password for user: {}", username);
                }
            } else {
                logger.warn("User not found: {}", username);
            }

        } catch (SQLException e) {
            logger.error("Error during login for user: {}", username, e);
        }

        return null;
    }

    /**
     * Get user by ID
     */
    public User getUserById(int userId) {
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT * FROM users WHERE user_id = ?")) {

            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return new User(
                    rs.getInt("user_id"),
                    rs.getString("username"),
                    rs.getString("email"),
                    rs.getString("password_hash"),
                    rs.getString("password_salt"),
                    rs.getBoolean("is_admin")
                );
            }

        } catch (SQLException e) {
            logger.error("Error retrieving user by ID: {}", userId, e);
        }

        return null;
    }

    /**
     * Check if username exists
     */
    public boolean userExists(String username) {
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT COUNT(*) FROM users WHERE username = ?")) {

            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            logger.error("Error checking if user exists: {}", username, e);
        }

        return false;
    }

    /**
     * Update last login timestamp
     */
    private void updateLastLogin(int userId) {
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                 "UPDATE users SET last_login = ? WHERE user_id = ?")) {

            stmt.setTimestamp(1, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setInt(2, userId);
            stmt.executeUpdate();

        } catch (SQLException e) {
            logger.warn("Error updating last login for user: {}", userId, e);
        }
    }

    /**
     * Change user password
     */
    public boolean changePassword(int userId, String oldPassword, String newPassword) {
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT password_hash FROM users WHERE user_id = ?")) {

            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String currentHash = rs.getString("password_hash");
                if (PasswordUtil.verifyPassword(oldPassword, currentHash)) {
                    if (!PasswordUtil.isStrongPassword(newPassword)) {
                        logger.warn("New password is not strong enough");
                        return false;
                    }

                    String newHash = PasswordUtil.hashPassword(newPassword);
                    try (PreparedStatement updateStmt = conn.prepareStatement(
                             "UPDATE users SET password_hash = ? WHERE user_id = ?")) {

                        updateStmt.setString(1, newHash);
                        updateStmt.setInt(2, userId);
                        updateStmt.executeUpdate();

                        logger.info("Password changed successfully for user: {}", userId);
                        return true;
                    }
                }
            }

        } catch (SQLException e) {
            logger.error("Error changing password for user: {}", userId, e);
        }

        return false;
    }

    /**
     * Get all registered users
     */
    public List<User> getAllUsers() {
        List<User> users = new ArrayList<>();

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "SELECT user_id, username, email, is_admin, created_at FROM users ORDER BY created_at DESC")) {

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                User user = new User();
                user.setUserId(rs.getInt("user_id"));
                user.setUsername(rs.getString("username"));
                user.setEmail(rs.getString("email"));
                user.setAdmin(rs.getBoolean("is_admin"));
                
                Timestamp createdAtTimestamp = rs.getTimestamp("created_at");
                if (createdAtTimestamp != null) {
                    user.setCreatedAt(createdAtTimestamp.toLocalDateTime());
                }
                
                users.add(user);
            }

            logger.info("Retrieved {} users from database", users.size());

        } catch (SQLException e) {
            logger.error("Error retrieving all users", e);
        }

        return users;
    }
}
