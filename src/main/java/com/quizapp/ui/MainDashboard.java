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

    public MainDashboard(User user) {
        this.currentUser = user;
    }

    public void show(Stage primaryStage) {
        primaryStage.setTitle("Online Quiz Application - Dashboard");
        primaryStage.setWidth(1000);
        primaryStage.setHeight(700);
        primaryStage.centerOnScreen();

        VBox root = new VBox();
        root.setStyle("-fx-border-color: #cccccc;");

        // Top menu bar
        HBox menuBar = createMenuBar(primaryStage);
        root.getChildren().add(menuBar);

        // Tab pane for different views
        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        // Available Quizzes Tab
        Tab quizzesTab = new Tab("Available Quizzes", createQuizzesView());
        quizzesTab.setStyle("-fx-font-size: 12;");

        // My Progress Tab
        Tab progressTab = new Tab("My Progress", createProgressView());
        progressTab.setStyle("-fx-font-size: 12;");

        // Leaderboard Tab
        Tab leaderboardTab = new Tab("Leaderboard", createLeaderboardView());
        leaderboardTab.setStyle("-fx-font-size: 12;");

        // Admin Panel Tab (only for admins)
        if (currentUser.isAdmin()) {
            Tab adminTab = new Tab("Admin Panel", createAdminView(primaryStage));
            adminTab.setStyle("-fx-font-size: 12;");
            tabPane.getTabs().addAll(quizzesTab, progressTab, leaderboardTab, adminTab);
        } else {
            tabPane.getTabs().addAll(quizzesTab, progressTab, leaderboardTab);
        }

        VBox.setVgrow(tabPane, javafx.scene.layout.Priority.ALWAYS);
        root.getChildren().add(tabPane);

        Scene scene = new Scene(root);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private HBox createMenuBar(Stage primaryStage) {
        HBox menuBar = new HBox();
        menuBar.setPadding(new Insets(10));
        menuBar.setStyle("-fx-background-color: #2c3e50; -fx-border-color: #34495e;");
        menuBar.setSpacing(20);
        menuBar.setAlignment(Pos.CENTER_LEFT);

        Label appTitle = new Label("Quiz App");
        appTitle.setStyle("-fx-font-size: 18; -fx-font-weight: bold; -fx-text-fill: white;");

        Label userLabel = new Label("Welcome, " + currentUser.getUsername());
        userLabel.setStyle("-fx-font-size: 12; -fx-text-fill: white;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, javafx.scene.layout.Priority.ALWAYS);

        Button profileButton = new Button("Profile");
        profileButton.setStyle("-fx-padding: 8; -fx-font-size: 11;");
        profileButton.setOnAction(e -> showProfileDialog());

        Button logoutButton = new Button("Logout");
        logoutButton.setStyle("-fx-padding: 8; -fx-font-size: 11; -fx-background-color: #e74c3c; -fx-text-fill: white;");
        logoutButton.setOnAction(e -> {
            LoginScreen loginScreen = new LoginScreen();
            loginScreen.show(primaryStage);
        });

        menuBar.getChildren().addAll(appTitle, userLabel, spacer, profileButton, logoutButton);

        return menuBar;
    }

    private VBox createQuizzesView() {
        VBox container = new VBox(10);
        container.setPadding(new Insets(20));

        Label title = new Label("Available Quizzes");
        title.setStyle("-fx-font-size: 18; -fx-font-weight: bold;");

        // Topic filter
        ComboBox<String> topicFilter = new ComboBox<>();
        topicFilter.getItems().add("All Topics");
        topicFilter.getItems().addAll(quizService.getAllTopics());
        topicFilter.setValue("All Topics");

        // Quiz list
        ListView<Quiz> quizListView = new ListView<>();
        quizListView.setPrefHeight(500);

        loadQuizzes(quizListView, topicFilter.getValue());

        topicFilter.setOnAction(e -> loadQuizzes(quizListView, topicFilter.getValue()));

        // Start quiz button
        Button startButton = new Button("Start Quiz");
        startButton.setStyle("-fx-padding: 8; -fx-font-size: 12;");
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

        container.getChildren().addAll(
            title,
            new Label("Filter by topic:"),
            topicFilter,
            new Separator(),
            quizListView,
            startButton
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
                    setText(String.format("%s - %d questions | Topic: %s",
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
                    setText(String.format("%s - Score: %d/%d (%.1f%%) - %s",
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
            newRow[4] = String.format("%.1f%%", (double) row[3]);
            leaderboardTable.getItems().add(newRow);
        }

        container.getChildren().addAll(title, new Separator(), leaderboardTable);

        return container;
    }

    private VBox createAdminView(Stage primaryStage) {
        VBox container = new VBox(10);
        container.setPadding(new Insets(20));

        Label title = new Label("Admin Panel");
        title.setStyle("-fx-font-size: 18; -fx-font-weight: bold;");

        Button createQuizButton = new Button("Create New Quiz");
        createQuizButton.setPrefWidth(200);
        createQuizButton.setStyle("-fx-padding: 10; -fx-font-size: 12;");
        createQuizButton.setOnAction(e -> {
            AdminQuizEditor editor = new AdminQuizEditor(currentUser);
            Stage editorStage = new Stage();
            editor.showCreateMode(editorStage);
        });

        Button manageQuizzesButton = new Button("Manage Quizzes");
        manageQuizzesButton.setPrefWidth(200);
        manageQuizzesButton.setStyle("-fx-padding: 10; -fx-font-size: 12;");
        manageQuizzesButton.setOnAction(e -> {
            AdminQuizManager manager = new AdminQuizManager();
            Stage managerStage = new Stage();
            manager.show(managerStage);
        });

        VBox adminOptions = new VBox(10);
        adminOptions.getChildren().addAll(createQuizButton, manageQuizzesButton);

        container.getChildren().addAll(title, new Separator(), adminOptions);

        return container;
    }

    private void showProfileDialog() {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("User Profile");
        dialog.setHeaderText("Profile Information");

        VBox content = new VBox(10);
        content.setPadding(new Insets(20));

        Label usernameLabel = new Label("Username: " + currentUser.getUsername());
        Label emailLabel = new Label("Email: " + currentUser.getEmail());
        Label adminLabel = new Label("Admin: " + (currentUser.isAdmin() ? "Yes" : "No"));

        content.getChildren().addAll(usernameLabel, emailLabel, adminLabel);

        dialog.getDialogPane().setContent(content);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        dialog.showAndWait();
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Information");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
