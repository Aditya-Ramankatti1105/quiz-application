package com.quizapp.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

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
        primaryStage.setWidth(600);
        primaryStage.setHeight(700);
        primaryStage.centerOnScreen();

        VBox root = new VBox();
        root.setStyle("-fx-background-color: " + BG_COLOR + ";");

        // Header
        VBox header = createHeader();
        root.getChildren().add(header);

        // Content area
        VBox contentArea = new VBox(40);
        contentArea.setPadding(new Insets(60, 40, 60, 40));
        contentArea.setAlignment(Pos.CENTER);

        // Admin Login Button
        Button adminButton = new Button("👨‍💼 Admin Login");
        adminButton.setPrefWidth(250);
        adminButton.setPrefHeight(80);
        adminButton.setStyle(getButtonStyle(ADMIN_COLOR));
        adminButton.setFont(new javafx.scene.text.Font(16));
        adminButton.setOnAction(e -> showAdminLogin(primaryStage));

        // User Login Button
        Button userButton = new Button("👤 User Login");
        userButton.setPrefWidth(250);
        userButton.setPrefHeight(80);
        userButton.setStyle(getButtonStyle(USER_COLOR));
        userButton.setFont(new javafx.scene.text.Font(16));
        userButton.setOnAction(e -> showUserLogin(primaryStage));

        // Description labels
        Label adminDesc = new Label("Administrators can create and\nmanage quizzes");
        adminDesc.setStyle("-fx-font-size: 12; -fx-text-fill: #7f8c8d; -fx-alignment: center;");

        Label userDesc = new Label("Regular users can take and\ntrack their quiz attempts");
        userDesc.setStyle("-fx-font-size: 12; -fx-text-fill: #7f8c8d; -fx-alignment: center;");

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
        header.setStyle("-fx-background-color: " + PRIMARY_COLOR + ";");
        header.setPadding(new Insets(30));
        header.setAlignment(Pos.CENTER);

        Label title = new Label("📚 Online Quiz Application");
        title.setStyle("-fx-font-size: 28; -fx-font-weight: bold; -fx-text-fill: white;");

        Label subtitle = new Label("Select Login Type");
        subtitle.setStyle("-fx-font-size: 14; -fx-text-fill: #ecf0f1;");

        header.getChildren().addAll(title, subtitle);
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
               "-fx-font-weight: bold; -fx-border-radius: 8; -fx-cursor: hand; " +
               "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 5, 0, 0, 2);";
    }
}
