package com.quizapp.database;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Handles database schema migrations and updates.
 */
public class DatabaseMigration {
    private static final Logger logger = LoggerFactory.getLogger(DatabaseMigration.class);

    /**
     * Run all necessary migrations
     */
    public static void runMigrations() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            addExplanationColumn(conn);
            logger.info("Database migrations completed successfully");
        } catch (SQLException e) {
            logger.error("Error running database migrations", e);
        }
    }

    /**
     * Add explanation column to questions table if it doesn't exist
     */
    private static void addExplanationColumn(Connection conn) throws SQLException {
        // Check if the column already exists
        DatabaseMetaData metaData = conn.getMetaData();
        ResultSet columns = metaData.getColumns(null, null, "questions", "explanation");
        
        if (!columns.next()) {
            // Column doesn't exist, add it
            try (Statement stmt = conn.createStatement()) {
                stmt.execute("ALTER TABLE questions ADD COLUMN explanation TEXT");
                logger.info("Added 'explanation' column to questions table");
            }
        } else {
            logger.debug("'explanation' column already exists in questions table");
        }
        columns.close();
    }
}
