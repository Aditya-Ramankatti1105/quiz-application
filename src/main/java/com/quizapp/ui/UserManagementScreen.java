package com.quizapp.ui;

import com.quizapp.model.User;
import com.quizapp.service.UserService;
import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@SuppressWarnings("unchecked")
public class UserManagementScreen {

    private static final String PRIMARY_COLOR = "#3498db";
    private static final String SECONDARY_COLOR = "#2c3e50";
    private static final String BG_COLOR = "#ecf0f1";
    private static final String ACCENT_COLOR = "#e74c3c";
    private static final String SUCCESS_COLOR = "#27ae60";
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm");
    
    private UserService userService;
    private TableView<User> userTable;

    public UserManagementScreen() {
        this.userService = new UserService();
    }

    public void show(Stage stage) {
        stage.setTitle("👥 User Management");
        
        // Set responsive window size based on screen dimensions
        javafx.geometry.Rectangle2D screenBounds = javafx.stage.Screen.getPrimary().getVisualBounds();
        double screenWidth = screenBounds.getWidth();
        double screenHeight = screenBounds.getHeight();
        
        // Adaptive sizing for user management - supports various screens
        double minWidth = screenWidth < 1400 ? 700 : 900;
        double minHeight = screenHeight < 800 ? 500 : 600;
        double windowWidth = Math.max(minWidth, Math.min(1400, screenWidth * 0.75));
        double windowHeight = Math.max(minHeight, Math.min(1000, screenHeight * 0.85));
        
        stage.setWidth(windowWidth);
        stage.setHeight(windowHeight);
        stage.centerOnScreen();
        
        // Make window resizable with adaptive constraints
        stage.setResizable(true);
        // Ensure minimums never exceed available screen space
        stage.setMinWidth(Math.min(minWidth, screenWidth * 0.9));
        stage.setMinHeight(Math.min(minHeight, screenHeight * 0.9));
        stage.setMaxWidth(screenWidth * 0.95);
        stage.setMaxHeight(screenHeight * 0.95);

        VBox root = new VBox(20);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background: linear-gradient(to bottom, #f5f7fa 0%, #e9ecef 100%)");

        // Title with card
        VBox headerCard = createHeaderCard();
        
        // Stats card
        HBox statsCard = createStatsCard();

        // User table card
        VBox tableCard = createTableCard();

        // Buttons
        HBox buttonBar = createButtonBar(stage);

        root.getChildren().addAll(headerCard, statsCard, tableCard, buttonBar);

        // Apply fade-in animation
        FadeTransition fadeIn = new FadeTransition(Duration.millis(500), root);
        fadeIn.setFromValue(0.0);
        fadeIn.setToValue(1.0);
        fadeIn.play();

        Scene scene = new Scene(root, windowWidth, windowHeight);
        stage.setScene(scene);
        stage.setTitle("👥 User Management");
        stage.show();
    }

    private VBox createHeaderCard() {
        VBox card = new VBox(10);
        card.setPadding(new Insets(20));
        card.setStyle("-fx-background: linear-gradient(to right, #667eea 0%, #764ba2 100%); " +
                      "-fx-background-radius: 12; " +
                      "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 12, 0, 0, 3);");

        Label title = new Label("👥 Registered Users");
        title.setStyle("-fx-font-size: 24; -fx-font-weight: bold; " +
                       "-fx-text-fill: white;");

        Label subtitle = new Label("View all registered users in the system");
        subtitle.setStyle("-fx-font-size: 13; -fx-text-fill: rgba(255,255,255,0.9);");

        card.getChildren().addAll(title, subtitle);
        return card;
    }

    private HBox createStatsCard() {
        List<User> allUsers = userService.getAllUsers();
        long adminCount = allUsers.stream().filter(User::isAdmin).count();
        long regularCount = allUsers.size() - adminCount;

        HBox container = new HBox(15);
        container.setAlignment(Pos.CENTER);

        // Total users card
        VBox totalCard = createStatCard("📊 Total Users", String.valueOf(allUsers.size()), PRIMARY_COLOR);
        
        // Admin users card
        VBox adminCard = createStatCard("👨‍💼 Administrators", String.valueOf(adminCount), ACCENT_COLOR);
        
        // Regular users card
        VBox regularCard = createStatCard("👤 Regular Users", String.valueOf(regularCount), SUCCESS_COLOR);

        container.getChildren().addAll(totalCard, adminCard, regularCard);
        return container;
    }

    private VBox createStatCard(String label, String value, String color) {
        VBox card = new VBox(8);
        card.setPadding(new Insets(20));
        card.setPrefWidth(250);
        card.setAlignment(Pos.CENTER);
        card.setStyle("-fx-background: linear-gradient(to bottom, white 0%, #f9f9f9 100%); " +
                      "-fx-background-radius: 12; " +
                      "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 3); " +
                      "-fx-border-color: #e0e0e0; -fx-border-width: 1; -fx-border-radius: 12;");

        Label titleLabel = new Label(label);
        titleLabel.setStyle("-fx-font-size: 13; -fx-text-fill: #7f8c8d;");

        Label valueLabel = new Label(value);
        valueLabel.setStyle("-fx-font-size: 32; -fx-font-weight: bold; -fx-text-fill: " + color + ";");

        card.getChildren().addAll(titleLabel, valueLabel);

        // Hover animation
        card.setOnMouseEntered(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(150), card);
            st.setToX(1.05);
            st.setToY(1.05);
            st.play();
        });
        card.setOnMouseExited(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(150), card);
            st.setToX(1.0);
            st.setToY(1.0);
            st.play();
        });

        return card;
    }

    private VBox createTableCard() {
        VBox card = new VBox(15);
        card.setPadding(new Insets(20));
        card.setStyle("-fx-background: linear-gradient(to bottom, white 0%, #f9f9f9 100%); " +
                      "-fx-background-radius: 12; " +
                      "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 12, 0, 0, 3); " +
                      "-fx-border-color: #e0e0e0; -fx-border-width: 1; -fx-border-radius: 12;");
        VBox.setVgrow(card, Priority.ALWAYS);

        Label tableTitle = new Label("📋 User Details");
        tableTitle.setStyle("-fx-font-size: 16; -fx-font-weight: bold; -fx-text-fill: " + SECONDARY_COLOR + ";");

        // Create table
        userTable = new TableView<>();
        userTable.setStyle("-fx-background-color: transparent;");
        VBox.setVgrow(userTable, Priority.ALWAYS);

        // Username column
        TableColumn<User, String> usernameCol = new TableColumn<>("Username");
        usernameCol.setCellValueFactory(new PropertyValueFactory<>("username"));
        usernameCol.setPrefWidth(200);
        usernameCol.setStyle("-fx-alignment: CENTER-LEFT;");

        // Email column
        TableColumn<User, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(new PropertyValueFactory<>("email"));
        emailCol.setPrefWidth(250);
        emailCol.setStyle("-fx-alignment: CENTER-LEFT;");

        // Role column
        TableColumn<User, Boolean> roleCol = new TableColumn<>("Role");
        roleCol.setCellValueFactory(new PropertyValueFactory<>("admin"));
        roleCol.setPrefWidth(150);
        roleCol.setCellFactory(column -> new TableCell<User, Boolean>() {
            @Override
            protected void updateItem(Boolean isAdmin, boolean empty) {
                super.updateItem(isAdmin, empty);
                if (empty || isAdmin == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(isAdmin ? "👨‍💼 Admin" : "👤 User");
                    setStyle("-fx-font-weight: bold; -fx-text-fill: " + 
                             (isAdmin ? ACCENT_COLOR : PRIMARY_COLOR) + ";");
                }
            }
        });

        // Registration date column
        TableColumn<User, LocalDateTime> dateCol = new TableColumn<>("Registered On");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("createdAt"));
        dateCol.setPrefWidth(180);
        dateCol.setCellFactory(column -> new TableCell<User, LocalDateTime>() {
            @Override
            protected void updateItem(LocalDateTime date, boolean empty) {
                super.updateItem(date, empty);
                if (empty || date == null) {
                    setText(null);
                } else {
                    setText(date.format(DATE_FORMAT));
                }
            }
        });

        userTable.getColumns().addAll(usernameCol, emailCol, roleCol, dateCol);

        // Load users
        loadUsers();

        card.getChildren().addAll(tableTitle, userTable);
        return card;
    }

    private void loadUsers() {
        List<User> users = userService.getAllUsers();
        userTable.getItems().setAll(users);
    }

    private HBox createButtonBar(Stage stage) {
        HBox buttonBar = new HBox(15);
        buttonBar.setAlignment(Pos.CENTER_RIGHT);

        Button refreshButton = new Button("🔄 Refresh");
        refreshButton.setPrefWidth(120);
        refreshButton.setPrefHeight(40);
        refreshButton.setStyle(getButtonStyle(SUCCESS_COLOR));
        refreshButton.setOnAction(e -> {
            loadUsers();
            showNotification("Users list refreshed!", SUCCESS_COLOR);
        });

        Button closeButton = new Button("✖️ Close");
        closeButton.setPrefWidth(120);
        closeButton.setPrefHeight(40);
        closeButton.setStyle(getButtonStyle(SECONDARY_COLOR));
        closeButton.setOnAction(e -> stage.close());

        // Hover effects
        addHoverEffect(refreshButton);
        addHoverEffect(closeButton);

        buttonBar.getChildren().addAll(refreshButton, closeButton);
        return buttonBar;
    }

    private String getButtonStyle(String color) {
        return "-fx-background-color: " + color + "; " +
               "-fx-text-fill: white; " +
               "-fx-font-size: 13; " +
               "-fx-font-weight: bold; " +
               "-fx-background-radius: 5; " +
               "-fx-cursor: hand;";
    }

    private void addHoverEffect(Button button) {
        button.setOnMouseEntered(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(100), button);
            st.setToX(1.05);
            st.setToY(1.05);
            st.play();
        });
        button.setOnMouseExited(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(100), button);
            st.setToX(1.0);
            st.setToY(1.0);
            st.play();
        });
    }

    private void showNotification(String message, String color) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Success");
        alert.setHeaderText(null);
        alert.setContentText(message);
        
        DialogPane dialogPane = alert.getDialogPane();
        dialogPane.setStyle("-fx-background-color: white;");
        
        alert.showAndWait();
    }
}
