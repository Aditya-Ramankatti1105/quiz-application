package com.quizapp.util;

import com.quizapp.database.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 * Utility to make a user an admin
 * Run this as a standalone program: java com.quizapp.util.MakeAdminUtil <username>
 */
public class MakeAdminUtil {
    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println("Usage: java com.quizapp.util.MakeAdminUtil <username>");
            System.exit(1);
        }
        
        String username = args[0];
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                 "UPDATE users SET is_admin = 1 WHERE username = ?")) {
            
            stmt.setString(1, username);
            int updated = stmt.executeUpdate();
            
            if (updated > 0) {
                System.out.println("✅ User '" + username + "' is now an admin!");
            } else {
                System.out.println("❌ User '" + username + "' not found.");
            }
            
        } catch (SQLException e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
