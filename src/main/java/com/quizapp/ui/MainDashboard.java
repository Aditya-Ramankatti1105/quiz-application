package com.quizapp.ui;

import com.quizapp.model.User;
import com.quizapp.model.Quiz;
import com.quizapp.model.QuizAttempt;
import com.quizapp.service.QuizService;
import com.quizapp.service.QuizAttemptService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * Main dashboard screen showing quiz list and user progress.
 */
public class MainDashboard {
    private static final Logger logger = LoggerFactory.getLogger(MainDashboard.class);
    private User currentUser;
    private QuizService quizService = new QuizService();
    private QuizAttemptService attemptService = new QuizAttemptService();
    private static final String PRIMARY_COLOR = "#3498db";
    private static final String SECONDARY_COLOR = "#2c3e50";
    private static final String BG_COLOR = "#ecf0f1";
    private static final String ACCENT_COLOR = "#e74c3c";
    private static final String SUCCESS_COLOR = "#27ae60";

    public MainDashboard(User user) {
        this.currentUser = user;
    }

    public void show(Stage primaryStage) {
        primaryStage.setTitle("Online Quiz Application - Dashboard");
        primaryStage.setWidth(1200);
        primaryStage.setHeight(750);
        primaryStage.centerOnScreen();

        VBox root = new VBox();
        root.setStyle("-fx-background-color: " + BG_COLOR + ";");

        // Top menu bar
        HBox menuBar = createMenuBar(primaryStage);
        root.getChildren().add(menuBar);

        // Tab pane for different views
        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabPane.setStyle("-fx-font-size: 13;");

        // Available Quizzes Tab
        Tab quizzesTab = createStyledTab("📝 Available Quizzes", createQuizzesView());

        // My Progress Tab
        Tab progressTab = createStyledTab("📊 My Progress", createProgressView());

        // Leaderboard Tab
        Tab leaderboardTab = createStyledTab("🏆 Leaderboard", createLeaderboardView());

        // Admin Panel Tab (only for admins)
        if (currentUser.isAdmin()) {
            Tab adminTab = createStyledTab("⚙️ Admin Panel", createAdminView(primaryStage));
            tabPane.getTabs().addAll(quizzesTab, progressTab, leaderboardTab, adminTab);
        } else {
            tabPane.getTabs().addAll(quizzesTab, progressTab, leaderboardTab);
        }

        VBox.setVgrow(tabPane, Priority.ALWAYS);
        root.getChildren().add(tabPane);

        Scene scene = new Scene(root);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private Tab createStyledTab(String title, VBox content) {
        Tab tab = new Tab(title, content);
        tab.setStyle("-fx-font-size: 13; -fx-font-weight: bold;");
        return tab;
    }

    private HBox createMenuBar(Stage primaryStage) {
        HBox menuBar = new HBox();
        menuBar.setPadding(new Insets(12, 20, 12, 20));
        menuBar.setStyle("-fx-background-color: " + SECONDARY_COLOR + ";");
        menuBar.setSpacing(20);
        menuBar.setAlignment(Pos.CENTER_LEFT);

        Label appTitle = new Label("📚 Quiz Master");
        appTitle.setStyle("-fx-font-size: 20; -fx-font-weight: bold; -fx-text-fill: white;");

        Label userLabel = new Label("👤 " + currentUser.getUsername());
        userLabel.setStyle("-fx-font-size: 13; -fx-text-fill: white;");
        
        if (currentUser.isAdmin()) {
            Label adminLabel = new Label("[ADMIN]");
            adminLabel.setStyle("-fx-font-size: 11; -fx-text-fill: #f39c12; -fx-font-weight: bold;");
            HBox userBox = new HBox(8);
            userBox.setAlignment(Pos.CENTER);
            userBox.getChildren().addAll(userLabel, adminLabel);
            
            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            Button profileButton = new Button("👤 Profile");
            profileButton.setStyle(getMenuButtonStyle());
            profileButton.setOnAction(e -> showProfileDialog());

            Button logoutButton = new Button("🚪 Logout");
            logoutButton.setStyle(getMenuButtonStyle() + "-fx-background-color: " + ACCENT_COLOR + ";");
            logoutButton.setOnAction(e -> {
                LoginScreen loginScreen = new LoginScreen();
                loginScreen.show(primaryStage);
            });

            menuBar.getChildren().addAll(appTitle, userBox, spacer, profileButton, logoutButton);
        } else {
            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            Button profileButton = new Button("👤 Profile");
            profileButton.setStyle(getMenuButtonStyle());
            profileButton.setOnAction(e -> showProfileDialog());

            Button logoutButton = new Button("🚪 Logout");
            logoutButton.setStyle(getMenuButtonStyle() + "-fx-background-color: " + ACCENT_COLOR + ";");
            logoutButton.setOnAction(e -> {
                LoginScreen loginScreen = new LoginScreen();
                loginScreen.show(primaryStage);
            });

            menuBar.getChildren().addAll(appTitle, userLabel, spacer, profileButton, logoutButton);
        }

        return menuBar;
    }

    private String getMenuButtonStyle() {
        return "-fx-padding: 8 15; -fx-font-size: 12; -fx-font-weight: bold; " +
               "-fx-background-color: #34495e; -fx-text-fill: white; -fx-border-radius: 4;";
    }

    private VBox createQuizzesView() {
        VBox container = new VBox(15);
        container.setPadding(new Insets(20));
        container.setStyle("-fx-background-color: " + BG_COLOR + ";");

        Label title = new Label("📝 Available Quizzes");
        title.setStyle("-fx-font-size: 20; -fx-font-weight: bold; -fx-text-fill: " + SECONDARY_COLOR + ";");

        // Topic filter
        HBox filterBox = new HBox(10);
        filterBox.setAlignment(Pos.CENTER_LEFT);
        Label filterLabel = new Label("Filter by Topic:");
        filterLabel.setStyle("-fx-font-weight: bold;");
        
        ComboBox<String> topicFilter = new ComboBox<>();
        topicFilter.getItems().add("All Topics");
        topicFilter.getItems().addAll(quizService.getAllTopics());
        topicFilter.setValue("All Topics");
        topicFilter.setPrefWidth(200);
        topicFilter.setStyle(getComboBoxStyle());

        filterBox.getChildren().addAll(filterLabel, topicFilter);

        // Quiz list
        ListView<Quiz> quizListView = new ListView<>();
        quizListView.setPrefHeight(500);
        quizListView.setStyle(getListViewStyle());

        loadQuizzes(quizListView, topicFilter.getValue());

        topicFilter.setOnAction(e -> loadQuizzes(quizListView, topicFilter.getValue()));

        // Start quiz button
        Button startButton = new Button("▶️ Start Quiz");
        startButton.setPrefWidth(150);
        startButton.setPrefHeight(40);
        startButton.setStyle(getActionButtonStyle(PRIMARY_COLOR));
        startButton.setOnAction(e -> {
            Quiz selectedQuiz = quizListView.getSelectionModel().getSelectedItem();
            if (selectedQuiz != null) {
                QuizTakingScreen quizScreen = new QuizTakingScreen(currentUser, selectedQuiz);
                Stage quizStage = new Stage();
                quizScreen.show(quizStage);
            } else {
                showAlert("Please select a quiz to start");
            }
        });

        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.getChildren().add(startButton);

        container.getChildren().addAll(
            title,
            filterBox,
            new Separator(),
            quizListView,
            buttonBox
        );

        return container;
    }

    private void loadQuizzes(ListView<Quiz> listView, String topic) {
        List<Quiz> quizzes;
        if ("All Topics".equals(topic)) {
            quizzes = quizService.getAllQuizzes();
        } else {
            quizzes = quizService.getQuizzesByTopic(topic);
        }

        listView.getItems().clear();
        listView.getItems().addAll(quizzes);

        listView.setCellFactory(param -> new ListCell<Quiz>() {
            @Override
            protected void updateItem(Quiz item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText("%s - %d questions | Topic: %s".formatted(
                        item.getTitle(), item.getQuestionCount(), item.getTopic()));
                }
            }
        });
    }

    private VBox createProgressView() {
        VBox container = new VBox(10);
        container.setPadding(new Insets(20));

        Label title = new Label("My Quiz History");
        title.setStyle("-fx-font-size: 18; -fx-font-weight: bold;");

        // Attempts list
        ListView<QuizAttempt> attemptsView = new ListView<>();
        attemptsView.setPrefHeight(500);

        List<QuizAttempt> attempts = attemptService.getUserAttempts(currentUser.getUserId());
        attemptsView.getItems().addAll(attempts);

        attemptsView.setCellFactory(param -> new ListCell<QuizAttempt>() {
            @Override
            protected void updateItem(QuizAttempt item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    Quiz quiz = quizService.getQuizById(item.getQuizId());
                    setText("%s - Score: %d/%d (%.1f%%) - %s".formatted(
                        quiz != null ? quiz.getTitle() : "Quiz",
                        item.getScore(), item.getTotalQuestions(),
                        item.getPercentage(), item.getAttemptDate()));
                }
            }
        });

        container.getChildren().addAll(title, new Separator(), attemptsView);

        return container;
    }

    private VBox createLeaderboardView() {
        VBox container = new VBox(10);
        container.setPadding(new Insets(20));

        Label title = new Label("Leaderboard");
        title.setStyle("-fx-font-size: 18; -fx-font-weight: bold;");

        // Overall leaderboard table
        TableView<Object[]> leaderboardTable = new TableView<>();
        leaderboardTable.setPrefHeight(500);

        TableColumn<Object[], String> rankCol = new TableColumn<>("Rank");
        TableColumn<Object[], String> usernameCol = new TableColumn<>("Username");
        TableColumn<Object[], String> scoreCol = new TableColumn<>("Total Score");
        TableColumn<Object[], String> attemptsCol = new TableColumn<>("Attempts");
        TableColumn<Object[], String> avgCol = new TableColumn<>("Avg %");

        leaderboardTable.getColumns().addAll(rankCol, usernameCol, scoreCol, attemptsCol, avgCol);

        List<Object[]> leaderboard = attemptService.getOverallLeaderboard(20);
        int rank = 1;
        for (Object[] row : leaderboard) {
            Object[] newRow = new Object[5];
            newRow[0] = rank++;
            newRow[1] = row[0];
            newRow[2] = row[2];
            newRow[3] = row[1];
            newRow[4] = "%.1f%%".formatted((double) row[3]);
            leaderboardTable.getItems().add(newRow);
        }

        container.getChildren().addAll(title, new Separator(), leaderboardTable);

        return container;
    }

    private VBox createAdminView(Stage primaryStage) {
        VBox container = new VBox(15);
        container.setPadding(new Insets(20));
        container.setStyle("-fx-background-color: " + BG_COLOR + ";");

        Label title = new Label("⚙️ Admin Panel");
        title.setStyle("-fx-font-size: 20; -fx-font-weight: bold; -fx-text-fill: " + SECONDARY_COLOR + ";");

        Button createQuizButton = new Button("➕ Create New Quiz");
        createQuizButton.setPrefWidth(220);
        createQuizButton.setPrefHeight(45);
        createQuizButton.setStyle(getActionButtonStyle(SUCCESS_COLOR));
        createQuizButton.setOnAction(e -> {
            AdminQuizEditor editor = new AdminQuizEditor(currentUser);
            Stage editorStage = new Stage();
            editor.showCreateMode(editorStage);
        });

        Button manageQuizzesButton = new Button("📋 Manage Quizzes");
        manageQuizzesButton.setPrefWidth(220);
        manageQuizzesButton.setPrefHeight(45);
        manageQuizzesButton.setStyle(getActionButtonStyle(PRIMARY_COLOR));
        manageQuizzesButton.setOnAction(e -> {
            AdminQuizManager manager = new AdminQuizManager();
            Stage managerStage = new Stage();
            manager.show(managerStage);
        });

        HBox adminOptions = new HBox(20);
        adminOptions.setAlignment(Pos.CENTER);
        adminOptions.getChildren().addAll(createQuizButton, manageQuizzesButton);

        container.getChildren().addAll(title, new Separator(), adminOptions);

        return container;
    }

    private void showProfileDialog() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("👤 User Profile");
        alert.setHeaderText("Your Profile Information");
        
        VBox content = new VBox(10);
        content.setPadding(new Insets(15));
        
        Label usernameLabel = new Label("Username: " + currentUser.getUsername());
        usernameLabel.setStyle("-fx-font-size: 13;");
        Label emailLabel = new Label("Email: " + currentUser.getEmail());
        emailLabel.setStyle("-fx-font-size: 13;");
        Label adminLabel = new Label("Role: " + (currentUser.isAdmin() ? "👨‍💼 Administrator" : "👤 Regular User"));
        adminLabel.setStyle("-fx-font-size: 13;");
        
        content.getChildren().addAll(usernameLabel, emailLabel, adminLabel);
        
        alert.getDialogPane().setContent(content);
        alert.showAndWait();
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Information");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private String getActionButtonStyle(String color) {
        return "-fx-background-color: " + color + "; -fx-text-fill: white; " +
               "-fx-font-weight: bold; -fx-border-radius: 4; -fx-cursor: hand; " +
               "-fx-font-size: 13;";
    }

    private String getComboBoxStyle() {
        return "-fx-font-size: 12;";
    }

    private String getListViewStyle() {
        return "-fx-control-inner-background: white; -fx-font-size: 12;";
    }

    private void loadProgressData() {
        // Implementation for loading progress data
    }
}


