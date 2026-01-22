package com.quizapp.ui;

import javafx.animation.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.util.Duration;

/**
 * Login selection screen allowing users to choose between Admin and User login.
 */
public class LoginSelectionScreen {
    private static final String PRIMARY_COLOR = "#3498db";
    private static final String ADMIN_COLOR = "#e74c3c";
    private static final String USER_COLOR = "#27ae60";
    private static final String BG_COLOR = "#ecf0f1";

    public void show(Stage primaryStage) {
        primaryStage.setTitle("Online Quiz Application - Select Login Type");
        
        // Set responsive window size based on screen dimensions
        javafx.geometry.Rectangle2D screenBounds = javafx.stage.Screen.getPrimary().getVisualBounds();
        double screenWidth = screenBounds.getWidth();
        double screenHeight = screenBounds.getHeight();
        
        // Set window size responsively
        double windowWidth = Math.max(500, Math.min(800, screenWidth * 0.4));
        double windowHeight = Math.max(600, Math.min(900, screenHeight * 0.8));
        
        primaryStage.setWidth(windowWidth);
        primaryStage.setHeight(windowHeight);
        primaryStage.centerOnScreen();
        
        // Make window resizable with constraints
        primaryStage.setResizable(true);
        primaryStage.setMinWidth(450);
        primaryStage.setMinHeight(550);

        VBox root = new VBox();
        root.setStyle("-fx-background: linear-gradient(to bottom right, #667eea 0%, #764ba2 50%, #f093fb 100%);");

        // Header
        VBox header = createHeader();
        root.getChildren().add(header);

        // Content area
        VBox contentArea = new VBox(40);
        contentArea.setPadding(new Insets(60, 40, 60, 40));
        contentArea.setAlignment(Pos.CENTER);

        // Admin Login Button with animations
        Button adminButton = new Button("👨‍💼 Admin Login");
        adminButton.setPrefWidth(280);
        adminButton.setPrefHeight(85);
        adminButton.setStyle(getButtonStyle(ADMIN_COLOR));
        adminButton.setFont(new javafx.scene.text.Font(18));
        addButtonAnimation(adminButton, ADMIN_COLOR);
        adminButton.setOnAction(e -> showAdminLogin(primaryStage));

        // User Login Button with animations
        Button userButton = new Button("👤 User Login");
        userButton.setPrefWidth(280);
        userButton.setPrefHeight(85);
        userButton.setStyle(getButtonStyle(USER_COLOR));
        userButton.setFont(new javafx.scene.text.Font(18));
        addButtonAnimation(userButton, USER_COLOR);
        userButton.setOnAction(e -> showUserLogin(primaryStage));

        // Description labels with white text
        Label adminDesc = new Label("Administrators can create and\nmanage quizzes");
        adminDesc.setStyle("-fx-font-size: 14; -fx-text-fill: rgba(255,255,255,0.9); -fx-alignment: center;");

        Label userDesc = new Label("Regular users can take and\ntrack their quiz attempts");
        userDesc.setStyle("-fx-font-size: 14; -fx-text-fill: rgba(255,255,255,0.9); -fx-alignment: center;");

        VBox adminBox = new VBox(10);
        adminBox.setAlignment(Pos.CENTER);
        adminBox.getChildren().addAll(adminButton, adminDesc);

        VBox userBox = new VBox(10);
        userBox.setAlignment(Pos.CENTER);
        userBox.getChildren().addAll(userButton, userDesc);

        contentArea.getChildren().addAll(adminBox, userBox);
        VBox.setVgrow(contentArea, Priority.ALWAYS);

        root.getChildren().add(contentArea);

        Scene scene = new Scene(root);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private VBox createHeader() {
        VBox header = new VBox();
        header.setStyle("-fx-background-color: transparent;");
        header.setPadding(new Insets(40));
        header.setAlignment(Pos.CENTER);

        Label title = new Label("📚 Online Quiz Application");
        title.setStyle("-fx-font-size: 36; -fx-font-weight: bold; -fx-text-fill: white; " +
                      "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 15, 0, 0, 3);");

        Label subtitle = new Label("Select Login Type");
        subtitle.setStyle("-fx-font-size: 18; -fx-text-fill: #ffffff; -fx-opacity: 0.95;");

        header.getChildren().addAll(title, subtitle);
        
        // Fade-in animation
        FadeTransition fadeIn = new FadeTransition(Duration.millis(1000), header);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        fadeIn.play();
        
        return header;
    }

    private void showAdminLogin(Stage primaryStage) {
        AdminLoginScreen adminLogin = new AdminLoginScreen();
        adminLogin.show(primaryStage);
    }

    private void showUserLogin(Stage primaryStage) {
        LoginScreen userLogin = new LoginScreen();
        userLogin.show(primaryStage);
    }

    private String getButtonStyle(String color) {
        return "-fx-background-color: " + color + "; -fx-text-fill: white; " +
               "-fx-font-weight: bold; -fx-font-size: 14; -fx-border-radius: 12; -fx-background-radius: 12; " +
               "-fx-padding: 15 30; -fx-cursor: hand; " +
               "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.35), 15, 0, 0, 5);";
    }
    
    private void addButtonAnimation(Button button, String color) {
        button.setOnMouseEntered(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(150), button);
            st.setToX(1.08);
            st.setToY(1.08);
            st.play();
            button.setStyle("-fx-background-color: derive(" + color + ", 15%); -fx-text-fill: white; " +
                          "-fx-font-weight: bold; -fx-border-radius: 15; -fx-background-radius: 15; " +
                          "-fx-cursor: hand; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.6), 18, 0, 0, 6);");
        });
        
        button.setOnMouseExited(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(150), button);
            st.setToX(1.0);
            st.setToY(1.0);
            st.play();
            button.setStyle(getButtonStyle(color));
        });
    }
}
