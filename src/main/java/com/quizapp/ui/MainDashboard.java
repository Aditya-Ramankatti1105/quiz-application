package com.quizapp.ui;

import com.quizapp.model.User;
import com.quizapp.model.Quiz;
import com.quizapp.model.QuizAttempt;
import com.quizapp.service.QuizService;
import com.quizapp.service.QuizAttemptService;
import javafx.animation.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.util.Duration;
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
        
        // Set responsive window size based on screen dimensions
        javafx.geometry.Rectangle2D screenBounds = javafx.stage.Screen.getPrimary().getVisualBounds();
        double screenWidth = screenBounds.getWidth();
        double screenHeight = screenBounds.getHeight();
        
        // Adaptive sizing: works on small laptops (1366x768) to large desktops (4K)
        // Set window to 85% of screen size with adaptive constraints
        double minWidth = screenWidth < 1400 ? 700 : 900;
        double minHeight = screenHeight < 800 ? 500 : 600;
        double maxWidth = screenWidth * 0.95;
        double maxHeight = screenHeight * 0.95;
        
        double windowWidth = Math.max(minWidth, Math.min(maxWidth, screenWidth * 0.85));
        double windowHeight = Math.max(minHeight, Math.min(maxHeight, screenHeight * 0.85));
        
        primaryStage.setWidth(windowWidth);
        primaryStage.setHeight(windowHeight);
        primaryStage.centerOnScreen();
        
        // Make window resizable with adaptive minimum size constraints
        primaryStage.setResizable(true);
        // Ensure minimums never exceed available screen space
        primaryStage.setMinWidth(Math.min(minWidth, screenWidth * 0.9));
        primaryStage.setMinHeight(Math.min(minHeight, screenHeight * 0.9));
        primaryStage.setMaxWidth(maxWidth);
        primaryStage.setMaxHeight(maxHeight);

        VBox root = new VBox();
        root.setStyle("-fx-background: linear-gradient(to bottom, #f5f7fa 0%, #e9ecef 100%);");;

        // Top menu bar
        HBox menuBar = createMenuBar(primaryStage);
        root.getChildren().add(menuBar);

        // Tab pane for different views
        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabPane.setStyle("-fx-font-size: 13; -fx-padding: 10; -fx-background-color: transparent; " +
                        "-fx-tab-min-height: 50; -fx-tab-min-width: 120;");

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

        Scene scene = new Scene(root, windowWidth, windowHeight);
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
        menuBar.setPadding(new Insets(18, 30, 18, 30));
        menuBar.setStyle("-fx-background-color: linear-gradient(to right, #667eea 0%, #764ba2 100%); " +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 12, 0, 0, 4);");
        menuBar.setSpacing(20);
        menuBar.setAlignment(Pos.CENTER_LEFT);

        Label appTitle = new Label("📚 Quiz Master");
        appTitle.setStyle("-fx-font-size: 22; -fx-font-weight: bold; -fx-text-fill: white;");
        
        // Add subtle glow animation
        FadeTransition glow = new FadeTransition(Duration.millis(2000), appTitle);
        glow.setFromValue(1.0);
        glow.setToValue(0.7);
        glow.setCycleCount(Animation.INDEFINITE);
        glow.setAutoReverse(true);
        glow.play();

        Label userLabel = new Label("👤 " + currentUser.getUsername());
        userLabel.setStyle("-fx-font-size: 14; -fx-text-fill: white; -fx-font-weight: bold;");
        
        if (currentUser.isAdmin()) {
            Label adminLabel = new Label("[ADMIN]");
            adminLabel.setStyle("-fx-font-size: 11; -fx-text-fill: #f39c12; -fx-font-weight: bold; " +
                               "-fx-background-color: rgba(243,156,18,0.2); -fx-padding: 3 8; " +
                               "-fx-background-radius: 10;");
            HBox userBox = new HBox(8);
            userBox.setAlignment(Pos.CENTER);
            userBox.getChildren().addAll(userLabel, adminLabel);
            
            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            Button profileButton = createMenuButton("👤 Profile", "#34495e");
            profileButton.setOnAction(e -> showProfileDialog());

            Button logoutButton = createMenuButton("🚪 Logout", ACCENT_COLOR);
            logoutButton.setOnAction(e -> {
                LoginScreen loginScreen = new LoginScreen();
                loginScreen.show(primaryStage);
            });

            menuBar.getChildren().addAll(appTitle, userBox, spacer, profileButton, logoutButton);
        } else {
            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            Button profileButton = createMenuButton("👤 Profile", "#34495e");
            profileButton.setOnAction(e -> showProfileDialog());

            Button logoutButton = createMenuButton("🚪 Logout", ACCENT_COLOR);
            logoutButton.setOnAction(e -> {
                LoginScreen loginScreen = new LoginScreen();
                loginScreen.show(primaryStage);
            });

            menuBar.getChildren().addAll(appTitle, userLabel, spacer, profileButton, logoutButton);
        }

        return menuBar;
    }

    private Button createMenuButton(String text, String color) {
        Button button = new Button(text);
        button.setStyle("-fx-padding: 10 18; -fx-font-size: 12; -fx-font-weight: bold; " +
                       "-fx-background-color: " + color + "; -fx-text-fill: white; " +
                       "-fx-background-radius: 8; -fx-cursor: hand; " +
                       "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 8, 0, 0, 2);");
        
        // Hover effect
        button.setOnMouseEntered(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(100), button);
            st.setToX(1.08);
            st.setToY(1.08);
            st.play();
        });
        button.setOnMouseExited(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(100), button);
            st.setToX(1.0);
            st.setToY(1.0);
            st.play();
        });
        
        return button;
    }
    
    private String getMenuButtonStyle() {
        return "-fx-padding: 8 15; -fx-font-size: 12; -fx-font-weight: bold; " +
               "-fx-background-color: #34495e; -fx-text-fill: white; -fx-border-radius: 4;";
    }

    private VBox createQuizzesView() {
        VBox container = new VBox(15);
        container.setPadding(new Insets(20));
        container.setStyle("-fx-background: linear-gradient(to bottom, #ffffff 0%, #f9f9f9 100%);");;

        Label title = new Label("📝 Available Quizzes");
        title.setStyle("-fx-font-size: 20; -fx-font-weight: bold; -fx-text-fill: " + SECONDARY_COLOR + ";");

        // Topic filter with responsive sizing
        HBox filterBox = new HBox(10);
        filterBox.setAlignment(Pos.CENTER_LEFT);
        filterBox.setStyle("-fx-padding: 12; -fx-background-color: white; -fx-background-radius: 10; " +
                          "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 8, 0, 0, 2);");
        
        Label filterLabel = new Label("🔍 Filter by Topic:");
        filterLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 12;");
        
        ComboBox<String> topicFilter = new ComboBox<>();
        topicFilter.getItems().add("All Topics");
        topicFilter.getItems().addAll(quizService.getAllTopics());
        topicFilter.setValue("All Topics");
        topicFilter.setPrefWidth(250);
        topicFilter.setMaxWidth(Double.MAX_VALUE);
        topicFilter.setStyle("-fx-font-size: 12; -fx-padding: 8; -fx-background-color: #f9f9f9; " +
                            "-fx-border-color: #e0e0e0; -fx-border-radius: 6; -fx-text-fill: #333;");
        
        HBox.setHgrow(topicFilter, Priority.SOMETIMES);

        filterBox.getChildren().addAll(filterLabel, topicFilter);

        // Quiz list with better scrolling
        ListView<Quiz> quizListView = new ListView<>();
        quizListView.setStyle(getListViewStyle());
        VBox.setVgrow(quizListView, Priority.ALWAYS);

        loadQuizzes(quizListView, topicFilter.getValue());

        topicFilter.setOnAction(e -> loadQuizzes(quizListView, topicFilter.getValue()));

        container.getChildren().addAll(
            title,
            filterBox,
            new Separator(),
            quizListView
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
                    setGraphic(null);
                    setStyle("");
                } else {
                    VBox card = new VBox(8);
                    card.setPadding(new Insets(12));
                    
                    // Check if this cell is selected
                    boolean isSelected = isSelected();
                    
                    if (isSelected) {
                        card.setStyle("-fx-background-color: #e3f2fd; -fx-background-radius: 8; " +
                                     "-fx-border-color: #667eea; -fx-border-radius: 8; -fx-border-width: 3; " +
                                     "-fx-effect: dropshadow(gaussian, rgba(102, 126, 234, 0.5), 12, 0, 0, 4);");
                    } else {
                        card.setStyle("-fx-background-color: white; -fx-background-radius: 8; " +
                                     "-fx-border-color: #e0e0e0; -fx-border-radius: 8; -fx-border-width: 1;");
                    }
                    
                    Label titleLabel = new Label("📝 " + item.getTitle());
                    titleLabel.setStyle("-fx-font-size: 15; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
                    
                    HBox metaBox = new HBox(15);
                    metaBox.setAlignment(Pos.CENTER_LEFT);
                    
                    Label topicLabel = new Label("🎯 " + item.getTopic());
                    topicLabel.setStyle("-fx-font-size: 12; -fx-text-fill: #667eea; -fx-font-weight: bold; " +
                                       "-fx-background-color: #f0f3ff; -fx-padding: 4 10; -fx-background-radius: 12;");
                    
                    Label questionsLabel = new Label("❓ " + item.getQuestionCount() + " questions");
                    questionsLabel.setStyle("-fx-font-size: 12; -fx-text-fill: #7f8c8d;");
                    
                    metaBox.getChildren().addAll(topicLabel, questionsLabel);
                    
                    // Add time limit if set
                    if (item.getTimeLimitMinutes() > 0) {
                        Label timeLabel = new Label("⏱️ " + item.getTimeLimitMinutes() + " min");
                        timeLabel.setStyle("-fx-font-size: 12; -fx-text-fill: #e74c3c; -fx-font-weight: bold; " +
                                          "-fx-background-color: #ffe5e5; -fx-padding: 4 10; -fx-background-radius: 12;");
                        metaBox.getChildren().add(timeLabel);
                    }
                    
                    // Add start button
                    Button quickStartButton = new Button("▶️ Start");
                    quickStartButton.setPrefWidth(100);
                    quickStartButton.setPrefHeight(35);
                    quickStartButton.setStyle("-fx-background-color: " + PRIMARY_COLOR + "; " +
                                             "-fx-text-fill: white; -fx-font-weight: bold; " +
                                             "-fx-background-radius: 6; -fx-font-size: 12;");
                    quickStartButton.setOnAction(e -> {
                        // Load the full quiz with all questions and options
                        Quiz fullQuiz = quizService.getQuizById(item.getQuizId());
                        if (fullQuiz != null && fullQuiz.getQuestions().size() > 0) {
                            QuizTakingScreen quizScreen = new QuizTakingScreen(currentUser, fullQuiz);
                            Stage quizStage = new Stage();
                            quizScreen.show(quizStage);
                        } else {
                            showAlert("⚠️ This quiz has no questions yet. Please contact the administrator.");
                        }
                    });
                    
                    // Add hover effect to button
                    quickStartButton.setOnMouseEntered(e -> {
                        ScaleTransition st = new ScaleTransition(Duration.millis(100), quickStartButton);
                        st.setToX(1.1);
                        st.setToY(1.1);
                        st.play();
                    });
                    quickStartButton.setOnMouseExited(e -> {
                        ScaleTransition st = new ScaleTransition(Duration.millis(100), quickStartButton);
                        st.setToX(1.0);
                        st.setToY(1.0);
                        st.play();
                    });
                    
                    HBox cardBottom = new HBox();
                    cardBottom.setAlignment(Pos.CENTER_RIGHT);
                    cardBottom.getChildren().add(quickStartButton);
                    
                    card.getChildren().addAll(titleLabel, metaBox, cardBottom);
                    
                    // Hover effect (only if not selected)
                    card.setOnMouseEntered(e -> {
                        if (!isSelected()) {
                            card.setStyle("-fx-background-color: #f8f9fa; -fx-background-radius: 8; " +
                                         "-fx-border-color: #ccc; -fx-border-radius: 8; -fx-border-width: 1; " +
                                         "-fx-cursor: hand;");
                        }
                        ScaleTransition st = new ScaleTransition(Duration.millis(100), card);
                        st.setToX(1.02);
                        st.setToY(1.02);
                        st.play();
                    });
                    
                    card.setOnMouseExited(e -> {
                        if (!isSelected()) {
                            card.setStyle("-fx-background-color: white; -fx-background-radius: 8; " +
                                         "-fx-border-color: #e0e0e0; -fx-border-radius: 8; -fx-border-width: 1;");
                        }
                        ScaleTransition st = new ScaleTransition(Duration.millis(100), card);
                        st.setToX(1.0);
                        st.setToY(1.0);
                        st.play();
                    });
                    
                    setGraphic(card);
                    setText(null);
                    setStyle("-fx-background-color: transparent;");
                }
            }
        });
    }

    private VBox createProgressView() {
        VBox container = new VBox(15);
        container.setPadding(new Insets(20));
        container.setStyle("-fx-background: linear-gradient(to bottom, #ffffff 0%, #f9f9f9 100%);");

        Label title = new Label("📊 My Quiz Progress");
        title.setStyle("-fx-font-size: 20; -fx-font-weight: bold; -fx-text-fill: " + SECONDARY_COLOR + ";");

        // Statistics summary box
        HBox statsummaryBox = createProgressSummaryBox();
        
        // Attempts list
        ListView<QuizAttempt> attemptsView = new ListView<>();
        attemptsView.setPrefHeight(400);
        attemptsView.setStyle(getListViewStyle());

        List<QuizAttempt> attempts = attemptService.getUserAttempts(currentUser.getUserId());
        
        if (attempts.isEmpty()) {
            Label emptyLabel = new Label("📝 No quiz attempts yet. Start taking quizzes to see your progress here!");
            emptyLabel.setStyle("-fx-font-size: 14; -fx-text-fill: #7f8c8d; -fx-padding: 50; -fx-alignment: center;");
            emptyLabel.setWrapText(true);
            VBox emptyBox = new VBox(emptyLabel);
            emptyBox.setAlignment(Pos.CENTER);
            emptyBox.setPrefHeight(400);
            container.getChildren().addAll(title, new Separator(), statsummaryBox, new Separator(), emptyBox);
            return container;
        }
        
        attemptsView.getItems().addAll(attempts);

        attemptsView.setCellFactory(param -> new ListCell<QuizAttempt>() {
            @Override
            protected void updateItem(QuizAttempt item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                    setStyle("");
                } else {
                    VBox card = new VBox(10);
                    card.setPadding(new Insets(15));
                    card.setStyle("-fx-background-color: white; -fx-background-radius: 8; " +
                                 "-fx-border-color: #e0e0e0; -fx-border-radius: 8; -fx-border-width: 1;");
                    
                    Quiz quiz = quizService.getQuizById(item.getQuizId());
                    String quizTitle = quiz != null ? quiz.getTitle() : "Quiz #" + item.getQuizId();
                    
                    Label titleLabel = new Label("📝 " + quizTitle);
                    titleLabel.setStyle("-fx-font-size: 15; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
                    
                    HBox statsBox = new HBox(20);
                    statsBox.setAlignment(Pos.CENTER_LEFT);
                    
                    // Score display
                    double percentage = item.getPercentage();
                    String scoreColor = percentage >= 80 ? SUCCESS_COLOR : (percentage >= 60 ? "#f39c12" : ACCENT_COLOR);
                    Label scoreLabel = new Label(String.format("🎯 Score: %d/%d", item.getScore(), item.getTotalQuestions()));
                    scoreLabel.setStyle("-fx-font-size: 13; -fx-text-fill: #2c3e50; -fx-font-weight: bold;");
                    
                    Label percentLabel = new Label(String.format("%.1f%%", percentage));
                    percentLabel.setStyle("-fx-font-size: 14; -fx-font-weight: bold; -fx-text-fill: " + scoreColor + "; " +
                                         "-fx-background-color: " + scoreColor + "22; -fx-padding: 4 10; -fx-background-radius: 12;");
                    
                    Label timeLabel = new Label("⏱️ " + formatTime(item.getTimeSpentSeconds()));
                    timeLabel.setStyle("-fx-font-size: 12; -fx-text-fill: #7f8c8d;");
                    
                    Label dateLabel = new Label("📅 " + item.getAttemptDate().toString());
                    dateLabel.setStyle("-fx-font-size: 12; -fx-text-fill: #7f8c8d;");
                    
                    statsBox.getChildren().addAll(scoreLabel, percentLabel, timeLabel, dateLabel);
                    
                    // Progress bar
                    ProgressBar progressBar = new ProgressBar(percentage / 100.0);
                    progressBar.setPrefHeight(8);
                    progressBar.setStyle("-fx-accent: " + scoreColor + ";");
                    
                    card.getChildren().addAll(titleLabel, statsBox, progressBar);
                    
                    // Hover effect
                    card.setOnMouseEntered(e -> {
                        card.setStyle("-fx-background-color: #f8f9fa; -fx-background-radius: 8; " +
                                     "-fx-border-color: " + PRIMARY_COLOR + "; -fx-border-radius: 8; -fx-border-width: 2;");
                    });
                    
                    card.setOnMouseExited(e -> {
                        card.setStyle("-fx-background-color: white; -fx-background-radius: 8; " +
                                     "-fx-border-color: #e0e0e0; -fx-border-radius: 8; -fx-border-width: 1;");
                    });
                    
                    setGraphic(card);
                    setText(null);
                    setStyle("-fx-background-color: transparent;");
                }
            }
        });

        container.getChildren().addAll(title, new Separator(), statsummaryBox, new Separator(), new Label("Recent Attempts:"), attemptsView);

        return container;
    }

    private HBox createProgressSummaryBox() {
        HBox summaryBox = new HBox(15);
        summaryBox.setPadding(new Insets(20));
        summaryBox.setStyle("-fx-background-color: white; -fx-background-radius: 10; " +
                           "-fx-border-color: #e0e0e0; -fx-border-radius: 10; -fx-border-width: 1; " +
                           "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 5, 0, 0, 2);");
        summaryBox.setAlignment(Pos.CENTER_LEFT);

        List<QuizAttempt> attempts = attemptService.getUserAttempts(currentUser.getUserId());
        
        // Total attempts
        VBox totalBox = createStatCard("📊", "Total Attempts", String.valueOf(attempts.size()), PRIMARY_COLOR);
        
        // Average score
        double avgScore = attempts.stream().mapToDouble(QuizAttempt::getPercentage).average().orElse(0);
        VBox avgBox = createStatCard("📈", "Average Score", String.format("%.1f%%", avgScore), 
                                    avgScore >= 80 ? SUCCESS_COLOR : (avgScore >= 60 ? "#f39c12" : ACCENT_COLOR));
        
        // Best score
        double bestScore = attempts.stream().mapToDouble(QuizAttempt::getPercentage).max().orElse(0);
        VBox bestBox = createStatCard("🏆", "Best Score", String.format("%.1f%%", bestScore), SUCCESS_COLOR);
        
        // Total time spent
        int totalSeconds = attempts.stream().mapToInt(QuizAttempt::getTimeSpentSeconds).sum();
        VBox timeBox = createStatCard("⏱️", "Total Time", formatTime(totalSeconds), "#667eea");
        
        summaryBox.getChildren().addAll(totalBox, avgBox, bestBox, timeBox);
        return summaryBox;
    }

    private VBox createStatCard(String icon, String label, String value, String color) {
        VBox card = new VBox(8);
        card.setPadding(new Insets(15));
        card.setStyle("-fx-background-color: " + color + "15; -fx-background-radius: 8; " +
                     "-fx-border-color: " + color + "; -fx-border-radius: 8; -fx-border-width: 1;");
        card.setAlignment(Pos.CENTER);
        card.setPrefWidth(150);

        Label iconLabel = new Label(icon);
        iconLabel.setStyle("-fx-font-size: 28;");

        Label labelNode = new Label(label);
        labelNode.setStyle("-fx-font-size: 12; -fx-text-fill: #7f8c8d;");

        Label valueLabel = new Label(value);
        valueLabel.setStyle("-fx-font-size: 18; -fx-font-weight: bold; -fx-text-fill: " + color + ";");

        card.getChildren().addAll(iconLabel, labelNode, valueLabel);
        return card;
    }

    @SuppressWarnings("unchecked")
    private VBox createLeaderboardView() {
        VBox container = new VBox(15);
        container.setPadding(new Insets(20));
        container.setStyle("-fx-background-color: " + BG_COLOR + ";");

        Label title = new Label("🏆 Global Leaderboard");
        title.setStyle("-fx-font-size: 20; -fx-font-weight: bold; -fx-text-fill: " + SECONDARY_COLOR + ";");

        // Get leaderboard data
        List<Object[]> leaderboard = attemptService.getOverallLeaderboard(50);

        // Find current user's rank
        int userRank = 0;
        for (int i = 0; i < leaderboard.size(); i++) {
            if (leaderboard.get(i)[0].toString().equals(currentUser.getUsername())) {
                userRank = i + 1;
                break;
            }
        }

        // Create user rank card
        VBox userRankCard = new VBox(10);
        userRankCard.setPadding(new Insets(20));
        userRankCard.setStyle("-fx-background-color: white; -fx-background-radius: 10; " +
                             "-fx-border-color: " + PRIMARY_COLOR + "; -fx-border-radius: 10; " +
                             "-fx-border-width: 2; -fx-effect: dropshadow(gaussian, rgba(52,149,235,0.3), 8, 0, 0, 3);");
        userRankCard.setAlignment(Pos.CENTER);

        Label yourRankLabel = new Label("Your Rank");
        yourRankLabel.setStyle("-fx-font-size: 14; -fx-text-fill: #7f8c8d;");

        Label rankNumberLabel = new Label(userRank > 0 ? "#" + userRank : "Not Ranked");
        rankNumberLabel.setStyle("-fx-font-size: 32; -fx-font-weight: bold; -fx-text-fill: " + PRIMARY_COLOR + ";");

        if (userRank > 0 && userRank <= leaderboard.size()) {
            Object[] userData = leaderboard.get(userRank - 1);
            double userAvg = (double) userData[3];
            Label userStatsLabel = new Label(String.format("Average Score: %.1f%%", userAvg));
            userStatsLabel.setStyle("-fx-font-size: 12; -fx-text-fill: #2c3e50;");
            userRankCard.getChildren().addAll(yourRankLabel, rankNumberLabel, userStatsLabel);
        } else {
            userRankCard.getChildren().addAll(yourRankLabel, rankNumberLabel);
        }

        // Top performers section
        Label topLabel = new Label("🥇 Top Performers");
        topLabel.setStyle("-fx-font-size: 16; -fx-font-weight: bold; -fx-text-fill: " + SECONDARY_COLOR + ";");

        VBox topPerformersBox = new VBox(10);

        for (int i = 0; i < Math.min(5, leaderboard.size()); i++) {
            Object[] row = leaderboard.get(i);
            HBox rankRow = createLeaderboardRankRow(i + 1, (String) row[0], (Integer) row[1], (Integer) row[2], (double) row[3]);
            topPerformersBox.getChildren().add(rankRow);
        }

        // All users leaderboard table
        Label allLabel = new Label("📊 All Users Leaderboard");
        allLabel.setStyle("-fx-font-size: 16; -fx-font-weight: bold; -fx-text-fill: " + SECONDARY_COLOR + ";");

        ListView<Object[]> leaderboardListView = new ListView<>();
        leaderboardListView.setPrefHeight(350);
        leaderboardListView.setStyle(getListViewStyle());
        
        leaderboardListView.getItems().addAll(leaderboard);
        leaderboardListView.setCellFactory(param -> new ListCell<Object[]>() {
            @Override
            protected void updateItem(Object[] item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                } else {
                    int rank = leaderboardListView.getItems().indexOf(item) + 1;
                    String username = (String) item[0];
                    Integer attempts = (Integer) item[1];
                    Integer totalScore = (Integer) item[2];
                    Double avgScore = (Double) item[3];
                    
                    HBox row = createLeaderboardRankRow(rank, username, attempts, totalScore, avgScore);
                    
                    // Highlight current user
                    if (username.equals(currentUser.getUsername())) {
                        row.setStyle(row.getStyle() + "-fx-background-color: #e3f2fd; -fx-border-color: " + PRIMARY_COLOR + "; " +
                                    "-fx-border-width: 1; -fx-padding: 5;");
                    }
                    
                    setGraphic(row);
                    setText(null);
                }
            }
        });

        container.getChildren().addAll(
            title,
            new Separator(),
            userRankCard,
            new Separator(),
            topLabel,
            topPerformersBox,
            new Separator(),
            allLabel,
            leaderboardListView
        );

        return container;
    }

    private HBox createLeaderboardRankRow(int rank, String username, int attempts, int totalScore, double avgScore) {
        HBox row = new HBox(20);
        row.setPadding(new Insets(12));
        row.setStyle("-fx-background-color: white; -fx-background-radius: 6; " +
                    "-fx-border-color: #f0f0f0; -fx-border-radius: 6; -fx-border-width: 1;");
        row.setAlignment(Pos.CENTER_LEFT);

        // Rank badge
        VBox rankBadge = new VBox();
        rankBadge.setPrefWidth(50);
        rankBadge.setAlignment(Pos.CENTER);
        String badgeColor = rank == 1 ? "#FFD700" : (rank == 2 ? "#C0C0C0" : (rank == 3 ? "#CD7F32" : "#e0e0e0"));
        String badgeIcon = rank == 1 ? "🥇" : (rank == 2 ? "🥈" : (rank == 3 ? "🥉" : rank + "."));
        rankBadge.setStyle("-fx-background-color: " + badgeColor + "40; -fx-background-radius: 8;");
        
        Label rankLabel = new Label(badgeIcon);
        rankLabel.setStyle("-fx-font-size: 18; -fx-font-weight: bold;");
        rankBadge.getChildren().add(rankLabel);

        // Username
        Label usernameLabel = new Label(username);
        usernameLabel.setStyle("-fx-font-size: 14; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        usernameLabel.setPrefWidth(150);

        // Attempts
        Label attemptsLabel = new Label("📝 " + attempts);
        attemptsLabel.setStyle("-fx-font-size: 12; -fx-text-fill: #7f8c8d;");
        attemptsLabel.setPrefWidth(80);

        // Total score
        Label totalScoreLabel = new Label("🎯 " + totalScore);
        totalScoreLabel.setStyle("-fx-font-size: 12; -fx-text-fill: #7f8c8d;");
        totalScoreLabel.setPrefWidth(100);

        // Average score with color coding
        String scoreColor = avgScore >= 80 ? SUCCESS_COLOR : (avgScore >= 60 ? "#f39c12" : ACCENT_COLOR);
        Label avgScoreLabel = new Label(String.format("📊 %.1f%%", avgScore));
        avgScoreLabel.setStyle("-fx-font-size: 12; -fx-font-weight: bold; -fx-text-fill: " + scoreColor + "; " +
                              "-fx-background-color: " + scoreColor + "22; -fx-padding: 4 8; -fx-background-radius: 8;");
        avgScoreLabel.setPrefWidth(120);

        row.getChildren().addAll(rankBadge, usernameLabel, attemptsLabel, totalScoreLabel, avgScoreLabel);
        return row;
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

        Button viewUsersButton = new Button("👥 View Users");
        viewUsersButton.setPrefWidth(220);
        viewUsersButton.setPrefHeight(45);
        viewUsersButton.setStyle(getActionButtonStyle(ACCENT_COLOR));
        viewUsersButton.setOnAction(e -> {
            UserManagementScreen userManagement = new UserManagementScreen();
            Stage userStage = new Stage();
            userManagement.show(userStage);
        });

        HBox adminOptions = new HBox(20);
        adminOptions.setAlignment(Pos.CENTER);
        adminOptions.getChildren().addAll(createQuizButton, manageQuizzesButton, viewUsersButton);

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

    private String formatTime(int seconds) {
        if (seconds < 60) {
            return seconds + "s";
        } else if (seconds < 3600) {
            int minutes = seconds / 60;
            int secs = seconds % 60;
            return String.format("%dm %ds", minutes, secs);
        } else {
            int hours = seconds / 3600;
            int minutes = (seconds % 3600) / 60;
            return String.format("%dh %dm", hours, minutes);
        }
    }

    private void loadProgressData() {
        // Implementation for loading progress data
    }
}


