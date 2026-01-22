package com.quizapp;

import com.quizapp.database.DatabaseConnection;
import com.quizapp.database.DatabaseInitializer;
import com.quizapp.database.DatabaseMigration;
import com.quizapp.ui.LoginSelectionScreen;
import javafx.application.Application;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Main application entry point for the Online Quiz Application.
 */
public class QuizApplication extends Application {
    private static final Logger logger = LoggerFactory.getLogger(QuizApplication.class);

    @Override
    public void start(Stage primaryStage) {
        try {
            logger.info("Starting Online Quiz Application");

            // Initialize database
            if (!DatabaseInitializer.isDatabaseInitialized()) {
                logger.info("Initializing database...");
                DatabaseInitializer.initializeDatabase();
            }
            
            // Run database migrations
            logger.info("Running database migrations...");
            DatabaseMigration.runMigrations();

            // Show login selection screen
            LoginSelectionScreen selectionScreen = new LoginSelectionScreen();
            selectionScreen.show(primaryStage);

        } catch (Exception e) {
            logger.error("Error starting application", e);
            System.exit(1);
        }
    }

    @Override
    public void stop() {
        logger.info("Stopping Online Quiz Application");
        DatabaseConnection.closeConnection();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
