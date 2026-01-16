package com.quizapp.ui;

import com.quizapp.model.User;
import com.quizapp.service.UserService;
import com.quizapp.util.ValidationUtil;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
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
    private static final String PRIMARY_COLOR = "#3498db";
    private static final String SECONDARY_COLOR = "#2c3e50";
    private static final String HOVER_COLOR = "#2980b9";
    private static final String BG_COLOR = "#ecf0f1";
    private static final String TEXT_LIGHT = "#7f8c8d";

    public void show(Stage primaryStage) {
        primaryStage.setTitle("Online Quiz Application - Login");
        primaryStage.setWidth(600);
        primaryStage.setHeight(700);
        primaryStage.centerOnScreen();

        VBox root = new VBox();
        root.setStyle("-fx-background-color: " + BG_COLOR + ";");

        // Header
        VBox header = createHeader();
        
        // Content area
        VBox contentArea = new VBox(20);
        contentArea.setPadding(new Insets(40));
        contentArea.setAlignment(Pos.TOP_CENTER);
        
        // Main card
        VBox card = new VBox(15);
        card.setPadding(new Insets(40));
        card.setStyle("-fx-background-color: white; -fx-border-radius: 10; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 2);");
        card.setPrefWidth(400);

        // Login Form
        VBox loginForm = createLoginForm(primaryStage);
        card.getChildren().add(loginForm);

        contentArea.getChildren().add(card);
        
        VBox.setVgrow(contentArea, Priority.ALWAYS);
        root.getChildren().addAll(header, contentArea);

        Scene scene = new Scene(root);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private VBox createHeader() {
        VBox header = new VBox();
        header.setStyle("-fx-background-color: " + PRIMARY_COLOR + ";");
        header.setPadding(new Insets(30));
        header.setAlignment(Pos.CENTER);

        Label title = new Label("📚 Online Quiz Application");
        title.setStyle("-fx-font-size: 28; -fx-font-weight: bold; -fx-text-fill: white;");

        Label subtitle = new Label("Test Your Knowledge");
        subtitle.setStyle("-fx-font-size: 14; -fx-text-fill: #ecf0f1;");

        header.getChildren().addAll(title, subtitle);
        return header;
    }

    private VBox createLoginForm(Stage primaryStage) {
        VBox form = new VBox(15);

        // Username field
        Label usernameLabel = new Label("Username");
        usernameLabel.setStyle("-fx-font-size: 13; -fx-font-weight: bold; -fx-text-fill: " + SECONDARY_COLOR + ";");
        TextField usernameField = new TextField();
        usernameField.setPromptText("Enter your username");
        usernameField.setPrefHeight(40);
        usernameField.setStyle(getTextFieldStyle());

        // Password field
        Label passwordLabel = new Label("Password");
        passwordLabel.setStyle("-fx-font-size: 13; -fx-font-weight: bold; -fx-text-fill: " + SECONDARY_COLOR + ";");
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter your password");
        passwordField.setPrefHeight(40);
        passwordField.setStyle(getTextFieldStyle());

        // Error message
        Label errorMessage = new Label();
        errorMessage.setStyle("-fx-text-fill: #e74c3c; -fx-font-size: 12; -fx-font-weight: bold;");
        errorMessage.setWrapText(true);

        // Login button
        Button loginButton = new Button("Sign In");
        loginButton.setPrefWidth(Double.MAX_VALUE);
        loginButton.setPrefHeight(45);
        loginButton.setStyle(getButtonStyle(PRIMARY_COLOR, HOVER_COLOR));
        loginButton.setFont(new javafx.scene.text.Font(14));

        loginButton.setOnAction(e -> {
            String username = usernameField.getText().trim();
            String password = passwordField.getText();

            if (ValidationUtil.isEmpty(username) || ValidationUtil.isEmpty(password)) {
                errorMessage.setText("❌ Please enter both username and password");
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
                errorMessage.setText("❌ Invalid username or password");
            }
        });

        // Registration prompt
        HBox registerBox = new HBox(10);
        registerBox.setAlignment(Pos.CENTER);
        registerBox.setStyle("-fx-padding: 15; -fx-background-color: #f8f9fa; -fx-border-radius: 5;");
        
        Label registerLabel = new Label("Don't have an account?");
        registerLabel.setStyle("-fx-font-size: 12; -fx-text-fill: " + TEXT_LIGHT + ";");

        Button registerButton = new Button("Create Account");
        registerButton.setStyle(getButtonStyle("#27ae60", "#229954"));
        registerButton.setPrefWidth(150);
        registerButton.setOnAction(e -> showRegistrationScreen(primaryStage));

        registerBox.getChildren().addAll(registerLabel, registerButton);

        // Back button
        Button backButton = new Button("← Back");
        backButton.setPrefWidth(Double.MAX_VALUE);
        backButton.setPrefHeight(40);
        backButton.setStyle(getSecondaryButtonStyle());
        backButton.setOnAction(e -> {
            LoginSelectionScreen selectionScreen = new LoginSelectionScreen();
            selectionScreen.show(primaryStage);
        });

        form.getChildren().addAll(
            usernameLabel, usernameField,
            passwordLabel, passwordField,
            errorMessage,
            loginButton,
            new Separator(),
            registerBox,
            backButton
        );

        return form;
    }

    private void showRegistrationScreen(Stage stage) {
        RegistrationScreen registrationScreen = new RegistrationScreen();
        registrationScreen.show(stage);
    }

    private String getTextFieldStyle() {
        return "-fx-border-color: #bdc3c7; -fx-border-radius: 5; -fx-padding: 10; " +
               "-fx-font-size: 12; -fx-border-width: 1;";
    }

    private String getButtonStyle(String baseColor, String hoverColor) {
        return "-fx-background-color: " + baseColor + "; -fx-text-fill: white; " +
               "-fx-font-weight: bold; -fx-border-radius: 5; -fx-cursor: hand;";
    }

    private String getSecondaryButtonStyle() {
        return "-fx-background-color: #95a5a6; -fx-text-fill: white; " +
               "-fx-font-weight: bold; -fx-border-radius: 5; -fx-cursor: hand;";
    }
}

