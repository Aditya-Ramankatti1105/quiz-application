package com.quizapp.ui;

import com.quizapp.service.UserService;
import com.quizapp.util.PasswordUtil;
import com.quizapp.util.ValidationUtil;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Screen;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Registration screen UI for user account creation.
 */
public class RegistrationScreen {
    private static final Logger logger = LoggerFactory.getLogger(RegistrationScreen.class);
    private UserService userService = new UserService();
    private static final String PRIMARY_COLOR = "#27ae60";
    private static final String SECONDARY_COLOR = "#2c3e50";
    private static final String BG_COLOR = "#ecf0f1";
    private static final String TEXT_LIGHT = "#7f8c8d";

    public void show(Stage primaryStage) {
        primaryStage.setTitle("Online Quiz Application - Register");
        
        // Set responsive window size based on screen dimensions
        javafx.geometry.Rectangle2D screenBounds = javafx.stage.Screen.getPrimary().getVisualBounds();
        double screenWidth = screenBounds.getWidth();
        double screenHeight = screenBounds.getHeight();
        
        // Adaptive sizing for registration screen - supports various devices
        double minWidth = screenWidth < 1024 ? 400 : 450;
        double minHeight = screenHeight < 768 ? 600 : 650;
        double windowWidth = Math.max(minWidth, Math.min(800, screenWidth * 0.4));
        double windowHeight = Math.max(minHeight, Math.min(1000, screenHeight * 0.9));
        
        primaryStage.setWidth(windowWidth);
        primaryStage.setHeight(windowHeight);
        primaryStage.centerOnScreen();
        
        // Make window resizable with adaptive constraints
        primaryStage.setResizable(true);
        // Ensure minimums never exceed available screen space
        primaryStage.setMinWidth(Math.min(minWidth, screenWidth * 0.8));
        primaryStage.setMinHeight(Math.min(minHeight, screenHeight * 0.9));
        primaryStage.setMaxWidth(screenWidth * 0.8);
        primaryStage.setMaxHeight(screenHeight * 0.95);

        VBox root = new VBox();
        root.setStyle("-fx-background: linear-gradient(to bottom right, #f5f7fa 0%, #c3cfe2 100%);");

        // Header
        VBox header = createHeader();
        
        // Content area with scrolling support
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: " + BG_COLOR + "; -fx-padding: 0;");
        
        VBox contentArea = new VBox(20);
        contentArea.setPadding(new Insets(30, 20, 30, 20));
        contentArea.setAlignment(Pos.TOP_CENTER);
        
        // Main card
        VBox card = new VBox(15);
        card.setPadding(new Insets(30));
        card.setStyle("-fx-background-color: white; -fx-border-radius: 10; " +
                     "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 2);");
        card.setMaxWidth(600);

        // Registration Form
        VBox form = createRegistrationForm(primaryStage);
        card.getChildren().add(form);

        contentArea.getChildren().add(card);
        scrollPane.setContent(contentArea);
        
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        root.getChildren().addAll(header, scrollPane);

        Scene scene = new Scene(root, windowWidth, windowHeight);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private VBox createHeader() {
        VBox header = new VBox();
        header.setStyle("-fx-background-color: " + PRIMARY_COLOR + ";");
        header.setPadding(new Insets(30));
        header.setAlignment(Pos.CENTER);

        Label title = new Label("📝 Create Your Account");
        title.setStyle("-fx-font-size: 28; -fx-font-weight: bold; -fx-text-fill: white;");

        Label subtitle = new Label("Join the Quiz Community");
        subtitle.setStyle("-fx-font-size: 14; -fx-text-fill: #ecf0f1;");

        header.getChildren().addAll(title, subtitle);
        return header;
    }

    private VBox createRegistrationForm(Stage primaryStage) {
        VBox form = new VBox(12);

        // Username field
        Label usernameLabel = new Label("Username");
        usernameLabel.setStyle("-fx-font-size: 13; -fx-font-weight: bold; -fx-text-fill: " + SECONDARY_COLOR + ";");
        TextField usernameField = new TextField();
        usernameField.setPromptText("3-20 alphanumeric characters");
        usernameField.setPrefHeight(40);
        usernameField.setStyle(getTextFieldStyle());

        // Email field
        Label emailLabel = new Label("Email Address");
        emailLabel.setStyle("-fx-font-size: 13; -fx-font-weight: bold; -fx-text-fill: " + SECONDARY_COLOR + ";");
        TextField emailField = new TextField();
        emailField.setPromptText("Enter your email");
        emailField.setPrefHeight(40);
        emailField.setStyle(getTextFieldStyle());

        // Password field
        Label passwordLabel = new Label("Password");
        passwordLabel.setStyle("-fx-font-size: 13; -fx-font-weight: bold; -fx-text-fill: " + SECONDARY_COLOR + ";");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Min 8 chars, 1 uppercase, 1 lowercase, 1 digit");
        passwordField.setPrefHeight(40);
        passwordField.setStyle(getTextFieldStyle());

        // Confirm password field
        Label confirmPasswordLabel = new Label("Confirm Password");
        confirmPasswordLabel.setStyle("-fx-font-size: 13; -fx-font-weight: bold; -fx-text-fill: " + SECONDARY_COLOR + ";");
        PasswordField confirmPasswordField = new PasswordField();
        confirmPasswordField.setPromptText("Re-enter your password");
        confirmPasswordField.setPrefHeight(40);
        confirmPasswordField.setStyle(getTextFieldStyle());

        // Error message
        Label errorMessage = new Label();
        errorMessage.setStyle("-fx-text-fill: #e74c3c; -fx-font-size: 12; -fx-font-weight: bold;");
        errorMessage.setWrapText(true);

        // Success message
        Label successMessage = new Label();
        successMessage.setStyle("-fx-text-fill: #27ae60; -fx-font-size: 12; -fx-font-weight: bold;");
        successMessage.setWrapText(true);

        // Register button
        Button registerButton = new Button("Create Account");
        registerButton.setPrefWidth(Double.MAX_VALUE);
        registerButton.setPrefHeight(45);
        registerButton.setStyle(getButtonStyle(PRIMARY_COLOR));
        registerButton.setFont(new javafx.scene.text.Font(14));

        registerButton.setOnAction(e -> {
            String username = usernameField.getText().trim();
            String email = emailField.getText().trim();
            String password = passwordField.getText();
            String confirmPassword = confirmPasswordField.getText();

            errorMessage.setText("");
            successMessage.setText("");

            // Validation
            if (!ValidationUtil.isValidUsername(username)) {
                errorMessage.setText("❌ Invalid username. Use 3-20 alphanumeric characters");
                return;
            }

            if (!ValidationUtil.isValidEmail(email)) {
                errorMessage.setText("❌ Invalid email format");
                return;
            }

            if (!PasswordUtil.isStrongPassword(password)) {
                errorMessage.setText("❌ Weak password. Use min 8 chars with 1 uppercase, 1 lowercase, 1 digit");
                return;
            }

            if (!password.equals(confirmPassword)) {
                errorMessage.setText("❌ Passwords do not match");
                return;
            }

            if (userService.userExists(username)) {
                errorMessage.setText("❌ Username already exists");
                return;
            }

            // Register user
            if (userService.registerUser(username, email, password)) {
                successMessage.setText("✓ Account created successfully! Redirecting to login...");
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
                errorMessage.setText("❌ Registration failed. Please try again.");
            }
        });

        // Back to login button
        Button backButton = new Button("← Back to Login");
        backButton.setPrefWidth(Double.MAX_VALUE);
        backButton.setPrefHeight(40);
        backButton.setStyle(getSecondaryButtonStyle());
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
            registerButton,
            new Separator(),
            backButton
        );

        return form;
    }

    private String getTextFieldStyle() {
        return "-fx-border-color: #bdc3c7; -fx-border-radius: 5; -fx-padding: 10; " +
               "-fx-font-size: 12; -fx-border-width: 1;";
    }

    private String getButtonStyle(String baseColor) {
        return "-fx-background-color: " + baseColor + "; -fx-text-fill: white; " +
               "-fx-font-weight: bold; -fx-border-radius: 5; -fx-cursor: hand;";
    }

    private String getSecondaryButtonStyle() {
        return "-fx-background-color: #95a5a6; -fx-text-fill: white; " +
               "-fx-font-weight: bold; -fx-border-radius: 5; -fx-cursor: hand;";
    }
}
