package com.quizapp.ui;

import com.quizapp.service.UserService;
import com.quizapp.util.PasswordUtil;
import com.quizapp.util.ValidationUtil;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Registration screen UI for user account creation.
 */
public class RegistrationScreen {
    private static final Logger logger = LoggerFactory.getLogger(RegistrationScreen.class);
    private UserService userService = new UserService();

    public void show(Stage primaryStage) {
        primaryStage.setTitle("Online Quiz Application - Register");
        primaryStage.setWidth(500);
        primaryStage.setHeight(700);
        primaryStage.centerOnScreen();

        VBox root = new VBox(15);
        root.setPadding(new Insets(40));
        root.setAlignment(Pos.TOP_CENTER);

        // Title
        Label title = new Label("Create Account");
        title.setStyle("-fx-font-size: 28; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        Label subtitle = new Label("Register to get started");
        subtitle.setStyle("-fx-font-size: 14; -fx-text-fill: #7f8c8d;");

        // Registration Form
        VBox form = createRegistrationForm(primaryStage);

        root.getChildren().addAll(title, subtitle, new Separator(), form);

        ScrollPane scrollPane = new ScrollPane(root);
        scrollPane.setFitToWidth(true);

        Scene scene = new Scene(scrollPane);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private VBox createRegistrationForm(Stage primaryStage) {
        VBox form = new VBox(12);
        form.setPrefWidth(300);

        // Username field
        Label usernameLabel = new Label("Username:");
        usernameLabel.setStyle("-fx-font-size: 12; -fx-font-weight: bold;");
        TextField usernameField = new TextField();
        usernameField.setPromptText("3-20 alphanumeric characters");
        usernameField.setPrefHeight(35);

        // Email field
        Label emailLabel = new Label("Email:");
        emailLabel.setStyle("-fx-font-size: 12; -fx-font-weight: bold;");
        TextField emailField = new TextField();
        emailField.setPromptText("Enter your email");
        emailField.setPrefHeight(35);

        // Password field
        Label passwordLabel = new Label("Password:");
        passwordLabel.setStyle("-fx-font-size: 12; -fx-font-weight: bold;");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Min 8 chars, 1 uppercase, 1 lowercase, 1 digit");
        passwordField.setPrefHeight(35);

        // Confirm password field
        Label confirmPasswordLabel = new Label("Confirm Password:");
        confirmPasswordLabel.setStyle("-fx-font-size: 12; -fx-font-weight: bold;");
        PasswordField confirmPasswordField = new PasswordField();
        confirmPasswordField.setPromptText("Re-enter your password");
        confirmPasswordField.setPrefHeight(35);

        // Error message
        Label errorMessage = new Label();
        errorMessage.setStyle("-fx-text-fill: #e74c3c; -fx-font-size: 11;");
        errorMessage.setWrapText(true);

        // Success message
        Label successMessage = new Label();
        successMessage.setStyle("-fx-text-fill: #27ae60; -fx-font-size: 11;");
        successMessage.setWrapText(true);

        // Register button
        Button registerButton = new Button("Create Account");
        registerButton.setPrefWidth(300);
        registerButton.setPrefHeight(40);
        registerButton.setStyle("-fx-padding: 10; -fx-font-size: 14; -fx-font-weight: bold; " +
                              "-fx-background-color: #27ae60; -fx-text-fill: white;");

        registerButton.setOnAction(e -> {
            String username = usernameField.getText().trim();
            String email = emailField.getText().trim();
            String password = passwordField.getText();
            String confirmPassword = confirmPasswordField.getText();

            errorMessage.setText("");
            successMessage.setText("");

            // Validation
            if (!ValidationUtil.isValidUsername(username)) {
                errorMessage.setText("Invalid username. Use 3-20 alphanumeric characters");
                return;
            }

            if (!ValidationUtil.isValidEmail(email)) {
                errorMessage.setText("Invalid email format");
                return;
            }

            if (!PasswordUtil.isStrongPassword(password)) {
                errorMessage.setText("Weak password. Use min 8 chars with 1 uppercase, 1 lowercase, 1 digit");
                return;
            }

            if (!password.equals(confirmPassword)) {
                errorMessage.setText("Passwords do not match");
                return;
            }

            if (userService.userExists(username)) {
                errorMessage.setText("Username already exists");
                return;
            }

            // Register user
            if (userService.registerUser(username, email, password)) {
                successMessage.setText("Account created successfully! Redirecting to login...");
                logger.info("User registered successfully: {}", username);

                // Redirect to login after 2 seconds
                new java.util.Timer().schedule(new java.util.TimerTask() {
                    @Override
                    public void run() {
                        LoginScreen loginScreen = new LoginScreen();
                        javafx.application.Platform.runLater(() -> loginScreen.show(primaryStage));
                    }
                }, 2000);
            } else {
                errorMessage.setText("Registration failed. Please try again.");
            }
        });

        // Back to login button
        Button backButton = new Button("Back to Login");
        backButton.setPrefWidth(300);
        backButton.setStyle("-fx-padding: 8; -fx-font-size: 12;");
        backButton.setOnAction(e -> {
            LoginScreen loginScreen = new LoginScreen();
            loginScreen.show(primaryStage);
        });

        form.getChildren().addAll(
            usernameLabel, usernameField,
            emailLabel, emailField,
            passwordLabel, passwordField,
            confirmPasswordLabel, confirmPasswordField,
            errorMessage, successMessage,
            registerButton, new Separator(), backButton
        );

        return form;
    }
}
