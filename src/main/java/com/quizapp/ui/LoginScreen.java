package com.quizapp.ui;

import com.quizapp.model.User;
import com.quizapp.service.UserService;
import com.quizapp.util.ValidationUtil;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Login screen UI for user authentication.
 */
public class LoginScreen {
    private static final Logger logger = LoggerFactory.getLogger(LoginScreen.class);
    private UserService userService = new UserService();

    public void show(Stage primaryStage) {
        primaryStage.setTitle("Online Quiz Application - Login");
        primaryStage.setWidth(500);
        primaryStage.setHeight(600);
        primaryStage.centerOnScreen();

        VBox root = new VBox(15);
        root.setPadding(new Insets(40));
        root.setStyle("-fx-border-color: #cccccc; -fx-border-radius: 5;");

        // Title
        Label title = new Label("Online Quiz Application");
        title.setStyle("-fx-font-size: 28; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        Label subtitle = new Label("Login to continue");
        subtitle.setStyle("-fx-font-size: 14; -fx-text-fill: #7f8c8d;");

        // Login Form
        VBox loginForm = createLoginForm(primaryStage);

        // Separator
        Separator separator = new Separator();
        separator.setPrefWidth(300);

        // Registration prompt
        Label registerLabel = new Label("Don't have an account?");
        registerLabel.setStyle("-fx-font-size: 12;");

        Button registerButton = new Button("Create Account");
        registerButton.setPrefWidth(300);
        registerButton.setStyle("-fx-padding: 10; -fx-font-size: 14;");
        registerButton.setOnAction(e -> showRegistrationScreen(primaryStage));

        VBox registerBox = new VBox(5);
        registerBox.setAlignment(Pos.CENTER);
        registerBox.getChildren().addAll(separator, registerLabel, registerButton);

        root.getChildren().addAll(title, subtitle, new Separator(), loginForm, registerBox);
        root.setAlignment(Pos.TOP_CENTER);

        ScrollPane scrollPane = new ScrollPane(root);
        scrollPane.setFitToWidth(true);

        Scene scene = new Scene(scrollPane);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private VBox createLoginForm(Stage primaryStage) {
        VBox form = new VBox(10);
        form.setPrefWidth(300);

        // Username field
        Label usernameLabel = new Label("Username:");
        usernameLabel.setStyle("-fx-font-size: 12; -fx-font-weight: bold;");
        TextField usernameField = new TextField();
        usernameField.setPromptText("Enter your username");
        usernameField.setPrefHeight(35);

        // Password field
        Label passwordLabel = new Label("Password:");
        passwordLabel.setStyle("-fx-font-size: 12; -fx-font-weight: bold;");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter your password");
        passwordField.setPrefHeight(35);

        // Error message
        Label errorMessage = new Label();
        errorMessage.setStyle("-fx-text-fill: #e74c3c; -fx-font-size: 11;");
        errorMessage.setWrapText(true);

        // Login button
        Button loginButton = new Button("Login");
        loginButton.setPrefWidth(300);
        loginButton.setPrefHeight(40);
        loginButton.setStyle("-fx-padding: 10; -fx-font-size: 14; -fx-font-weight: bold; " +
                           "-fx-background-color: #3498db; -fx-text-fill: white;");

        loginButton.setOnAction(e -> {
            String username = usernameField.getText().trim();
            String password = passwordField.getText();

            if (ValidationUtil.isEmpty(username) || ValidationUtil.isEmpty(password)) {
                errorMessage.setText("Please enter both username and password");
                return;
            }

            User user = userService.loginUser(username, password);
            if (user != null) {
                errorMessage.setText("");
                logger.info("User logged in successfully: {}", username);
                // Navigate to main dashboard
                MainDashboard dashboard = new MainDashboard(user);
                dashboard.show(primaryStage);
            } else {
                errorMessage.setText("Invalid username or password");
            }
        });

        form.getChildren().addAll(
            usernameLabel, usernameField,
            passwordLabel, passwordField,
            errorMessage,
            loginButton
        );

        return form;
    }

    private void showRegistrationScreen(Stage stage) {
        RegistrationScreen registrationScreen = new RegistrationScreen();
        registrationScreen.show(stage);
    }
}
