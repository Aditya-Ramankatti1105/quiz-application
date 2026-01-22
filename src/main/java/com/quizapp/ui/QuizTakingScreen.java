package com.quizapp.ui;

import com.quizapp.model.User;
import com.quizapp.model.Quiz;
import com.quizapp.model.Question;
import com.quizapp.service.QuizAttemptService;
import javafx.animation.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;

/**
 * Quiz taking interface where users answer questions.
 */
public class QuizTakingScreen {
    private static final Logger logger = LoggerFactory.getLogger(QuizTakingScreen.class);
    private User currentUser;
    private Quiz quiz;
    private QuizAttemptService attemptService = new QuizAttemptService();
    private int currentQuestionIndex = 0;
    private List<Integer> userAnswers;
    private List<Boolean> answerLocked;
    private long startTime;
    private Timer timer;
    private Button nextButton;
    private Button submitButton;
    private Button submitAnswerButton;
    private VBox feedbackContainer;
    private boolean answerSubmitted = false;
    private List<RadioButton> currentOptionButtons = new ArrayList<>();

    public QuizTakingScreen(User user, Quiz quiz) {
        this.currentUser = user;
        this.quiz = quiz;
        this.userAnswers = new ArrayList<>();
        this.answerLocked = new ArrayList<>();
        for (int i = 0; i < quiz.getQuestions().size(); i++) {
            userAnswers.add(-1);
            answerLocked.add(false);
        }
    }

    public void show(Stage primaryStage) {
        primaryStage.setTitle("Quiz - " + quiz.getTitle());
        
        // Set responsive window size based on screen dimensions
        javafx.geometry.Rectangle2D screenBounds = javafx.stage.Screen.getPrimary().getVisualBounds();
        double screenWidth = screenBounds.getWidth();
        double screenHeight = screenBounds.getHeight();
        
        // Adaptive sizing for various screen sizes
        double minWidth = screenWidth < 1400 ? 600 : 700;
        double minHeight = screenHeight < 800 ? 450 : 550;
        double maxWidth = screenWidth * 0.95;
        double maxHeight = screenHeight * 0.95;
        
        double windowWidth = Math.max(minWidth, Math.min(maxWidth, screenWidth * 0.8));
        double windowHeight = Math.max(minHeight, Math.min(maxHeight, screenHeight * 0.8));
        
        primaryStage.setWidth(windowWidth);
        primaryStage.setHeight(windowHeight);
        primaryStage.centerOnScreen();
        
        // Make window resizable with adaptive constraints
        primaryStage.setResizable(true);
        // Ensure minimums never exceed available screen space
        primaryStage.setMinWidth(Math.min(minWidth, screenWidth * 0.9));
        primaryStage.setMinHeight(Math.min(minHeight, screenHeight * 0.9));
        primaryStage.setMaxWidth(maxWidth);
        primaryStage.setMaxHeight(maxHeight);

        startTime = System.currentTimeMillis();

        VBox root = new VBox();
        root.setStyle("-fx-background: linear-gradient(to bottom, #f5f7fa 0%, #e9ecef 100%);");

        // Top bar with quiz title and timer
        HBox topBar = createTopBar(primaryStage);
        root.getChildren().add(topBar);

        // Question content
        ScrollPane questionScroll = new ScrollPane();
        questionScroll.setFitToWidth(true);
        VBox questionContainer = new VBox();
        questionContainer.setPadding(new Insets(20));
        questionContainer.setStyle("-fx-background-color: #ecf0f1;");
        
        questionScroll.setContent(questionContainer);
        VBox.setVgrow(questionScroll, javafx.scene.layout.Priority.ALWAYS);

        // Add question container to root
        root.getChildren().add(questionScroll);

        // Navigation bar
        HBox navBar = createNavigationBar(primaryStage, questionContainer, topBar);
        root.getChildren().add(navBar);

        displayQuestion(questionContainer);

        Scene scene = new Scene(root, windowWidth, windowHeight);
        primaryStage.setScene(scene);
        primaryStage.show();

        // Start timer
        startTimer(topBar);
    }

    private HBox createTopBar(Stage primaryStage) {
        HBox topBar = new HBox();
        topBar.setPadding(new Insets(18));
        topBar.setStyle("-fx-background-color: linear-gradient(to right, #667eea 0%, #764ba2 100%); " +
                       "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 10, 0, 0, 3);");
        topBar.setSpacing(10);
        topBar.setAlignment(Pos.CENTER_LEFT);

        Label quizTitle = new Label("📝 " + quiz.getTitle());
        quizTitle.setStyle("-fx-font-size: 20; -fx-font-weight: bold; -fx-text-fill: white;");
        
        // Add fade in animation
        FadeTransition fadeIn = new FadeTransition(Duration.millis(600), quizTitle);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        fadeIn.play();

        Region spacer = new Region();
        HBox.setHgrow(spacer, javafx.scene.layout.Priority.ALWAYS);

        Label timerLabel = new Label("⏱️ Time: 00:00");
        timerLabel.setStyle("-fx-font-size: 15; -fx-text-fill: #fff; -fx-font-weight: bold; " +
                           "-fx-background-color: rgba(0,0,0,0.2); -fx-padding: 8 15; -fx-background-radius: 20;");
        timerLabel.setId("timerLabel");

        Label questionCountLabel = new Label("📊 " + (currentQuestionIndex + 1) + "/" + quiz.getQuestions().size());
        questionCountLabel.setStyle("-fx-font-size: 14; -fx-text-fill: white; " +
                                   "-fx-background-color: rgba(0,0,0,0.2); -fx-padding: 6 12; -fx-background-radius: 15;");
        questionCountLabel.setId("questionCountLabel");

        topBar.getChildren().addAll(quizTitle, spacer, questionCountLabel, timerLabel);

        return topBar;
    }

    private HBox createNavigationBar(Stage primaryStage, VBox questionContainer, HBox topBar) {
        HBox navBar = new HBox();
        navBar.setPadding(new Insets(15));
        navBar.setStyle("-fx-background-color: white; " +
                       "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 8, 0, 0, -2);");
        navBar.setSpacing(15);
        navBar.setAlignment(Pos.CENTER);

        Button prevButton = createNavButton("◀ Previous", "#95a5a6");
        prevButton.setDisable(currentQuestionIndex == 0);
        prevButton.setOnAction(e -> {
            currentQuestionIndex--;
            answerSubmitted = false;
            prevButton.setDisable(currentQuestionIndex == 0);
            nextButton.setDisable(currentQuestionIndex == quiz.getQuestions().size() - 1);
            submitButton.setDisable(currentQuestionIndex != quiz.getQuestions().size() - 1);
            submitAnswerButton.setDisable(answerLocked.get(currentQuestionIndex));
            if (feedbackContainer != null) {
                feedbackContainer.getChildren().clear();
            }
            displayQuestion(questionContainer);
            updateTopBar(topBar);
        });

        nextButton = createNavButton("Next ▶", "#3498db");
        nextButton.setDisable(currentQuestionIndex == quiz.getQuestions().size() - 1);
        nextButton.setOnAction(e -> {
            currentQuestionIndex++;
            answerSubmitted = false;
            nextButton.setDisable(currentQuestionIndex == quiz.getQuestions().size() - 1);
            prevButton.setDisable(false);
            submitButton.setDisable(currentQuestionIndex != quiz.getQuestions().size() - 1);
            submitAnswerButton.setDisable(answerLocked.get(currentQuestionIndex));
            if (feedbackContainer != null) {
                feedbackContainer.getChildren().clear();
            }
            displayQuestion(questionContainer);
            updateTopBar(topBar);
        });

        submitAnswerButton = createNavButton("✓ Submit Answer", "#f39c12");
        submitAnswerButton.setOnAction(e -> {
            if (userAnswers.get(currentQuestionIndex) == -1) {
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setTitle("No Answer Selected");
                alert.setHeaderText(null);
                alert.setContentText("Please select an answer before submitting.");
                alert.showAndWait();
                return;
            }
            showAnswerFeedback(questionContainer);
            // Lock this question to prevent changes after submission
            answerLocked.set(currentQuestionIndex, true);
            submitAnswerButton.setDisable(true);
            // Disable option interactions
            for (RadioButton rb : currentOptionButtons) {
                rb.setDisable(true);
            }
        });

        submitButton = createNavButton("✓ Submit Quiz", "#27ae60");
        submitButton.setDisable(currentQuestionIndex != quiz.getQuestions().size() - 1);
        submitButton.setOnAction(e -> submitQuiz(primaryStage));

        Button exitButton = createNavButton("✕ Exit", "#e74c3c");
        exitButton.setOnAction(e -> {
            if (confirmExit()) {
                primaryStage.close();
            }
        });

        navBar.getChildren().addAll(prevButton, nextButton, new Separator(), submitAnswerButton, new Separator(), submitButton, exitButton);

        return navBar;
    }

    private void displayQuestion(VBox container) {
        container.getChildren().clear();
        container.setSpacing(15);
        container.setStyle("-fx-background-color: white; -fx-background-radius: 15; " +
                          "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 15, 0, 0, 5); " +
                          "-fx-padding: 20;");

        Question question = quiz.getQuestions().get(currentQuestionIndex);

        Label questionLabel = new Label("Question " + question.getQuestionNumber());
        questionLabel.setStyle("-fx-font-size: 13; -fx-font-weight: bold; -fx-text-fill: #667eea; " +
                              "-fx-background-color: #f0f3ff; -fx-padding: 6 12; -fx-background-radius: 20;");
        
        Label questionText = new Label(question.getQuestionText());
        questionText.setStyle("-fx-font-size: 16; -fx-font-weight: bold; -fx-wrap-text: true; " +
                             "-fx-text-fill: #2c3e50; -fx-padding: 10 0;");
        questionText.setWrapText(true);

        VBox optionsBox = new VBox(10);
        optionsBox.setStyle("-fx-padding: 10 0;");
        // Track current option buttons to allow disabling after submission
        currentOptionButtons.clear();

        ToggleGroup group = new ToggleGroup();
        String[] optionLetters = {"A", "B", "C", "D"};
        
        for (int i = 0; i < question.getOptions().size(); i++) {
            final int optionIndex = i;
            
            HBox optionCard = new HBox(12);
            optionCard.setAlignment(Pos.CENTER_LEFT);
            optionCard.setPadding(new Insets(12, 15, 12, 15));
            optionCard.setMaxWidth(Double.MAX_VALUE);
            optionCard.setStyle("-fx-background-color: #f8f9fa; -fx-background-radius: 8; " +
                               "-fx-border-color: #dee2e6; -fx-border-radius: 8; -fx-border-width: 2; " +
                               "-fx-cursor: hand;");
            
            RadioButton option = new RadioButton();
            option.setToggleGroup(group);
            option.setUserData(i);
            
            Label optionLetter = new Label(optionLetters[i]);
            optionLetter.setStyle("-fx-font-size: 12; -fx-font-weight: bold; -fx-text-fill: white; " +
                                 "-fx-background-color: #667eea; -fx-min-width: 30; -fx-min-height: 30; " +
                                 "-fx-alignment: center; -fx-background-radius: 50;");
            
            Label optionText = new Label(question.getOptions().get(i));
            optionText.setStyle("-fx-font-size: 13; -fx-wrap-text: true; -fx-text-fill: #495057;");
            optionText.setWrapText(true);
            HBox.setHgrow(optionText, javafx.scene.layout.Priority.ALWAYS);
            
            optionCard.getChildren().addAll(optionLetter, optionText, option);

            if (userAnswers.get(currentQuestionIndex) == i) {
                option.setSelected(true);
                optionCard.setStyle("-fx-background-color: #e3f2fd; -fx-background-radius: 10; " +
                                   "-fx-border-color: #667eea; -fx-border-radius: 10; -fx-border-width: 2; " +
                                   "-fx-cursor: hand;");
            }

            // If this question is locked, disable option interaction
            if (answerLocked.get(currentQuestionIndex)) {
                option.setDisable(true);
            }

            // Keep reference for later disabling
            currentOptionButtons.add(option);
            
            // Add hover effect
            optionCard.setOnMouseEntered(e -> {
                if (!option.isSelected()) {
                    optionCard.setStyle("-fx-background-color: #e9ecef; -fx-background-radius: 10; " +
                                       "-fx-border-color: #667eea; -fx-border-radius: 10; -fx-border-width: 2; " +
                                       "-fx-cursor: hand; -fx-scale-x: 1.02; -fx-scale-y: 1.02;");
                }
            });
            
            optionCard.setOnMouseExited(e -> {
                if (!option.isSelected()) {
                    optionCard.setStyle("-fx-background-color: #f8f9fa; -fx-background-radius: 10; " +
                                       "-fx-border-color: #dee2e6; -fx-border-radius: 10; -fx-border-width: 2; " +
                                       "-fx-cursor: hand;");
                }
            });
            
            // Handle option selection when clicking anywhere on the card
            optionCard.setOnMouseClicked(e -> {
                if (answerLocked.get(currentQuestionIndex)) {
                    Alert alert = new Alert(Alert.AlertType.INFORMATION);
                    alert.setTitle("Answer Locked");
                    alert.setHeaderText(null);
                    alert.setContentText("You have already submitted an answer for this question.");
                    alert.showAndWait();
                    return;
                }
                option.setSelected(true);
                userAnswers.set(currentQuestionIndex, optionIndex);
                // Update all option cards styling
                for (int j = 0; j < optionsBox.getChildren().size(); j++) {
                    HBox card = (HBox) optionsBox.getChildren().get(j);
                    if (j == optionIndex) {
                        card.setStyle("-fx-background-color: #e3f2fd; -fx-background-radius: 10; " +
                                     "-fx-border-color: #667eea; -fx-border-radius: 10; -fx-border-width: 2; " +
                                     "-fx-cursor: hand;");
                    } else {
                        card.setStyle("-fx-background-color: #f8f9fa; -fx-background-radius: 10; " +
                                     "-fx-border-color: #dee2e6; -fx-border-radius: 10; -fx-border-width: 2; " +
                                     "-fx-cursor: hand;");
                    }
                }
            });
            
            // Also handle when radio button itself is clicked
            option.setOnAction(e -> {
                if (answerLocked.get(currentQuestionIndex)) {
                    Alert alert = new Alert(Alert.AlertType.INFORMATION);
                    alert.setTitle("Answer Locked");
                    alert.setHeaderText(null);
                    alert.setContentText("You have already submitted an answer for this question.");
                    alert.showAndWait();
                    return;
                }
                userAnswers.set(currentQuestionIndex, optionIndex);
                // Update all option cards styling
                for (int j = 0; j < optionsBox.getChildren().size(); j++) {
                    HBox card = (HBox) optionsBox.getChildren().get(j);
                    if (j == optionIndex) {
                        card.setStyle("-fx-background-color: #e3f2fd; -fx-background-radius: 10; " +
                                     "-fx-border-color: #667eea; -fx-border-radius: 10; -fx-border-width: 2; " +
                                     "-fx-cursor: hand;");
                    } else {
                        card.setStyle("-fx-background-color: #f8f9fa; -fx-background-radius: 10; " +
                                     "-fx-border-color: #dee2e6; -fx-border-radius: 10; -fx-border-width: 2; " +
                                     "-fx-cursor: hand;");
                    }
                }
            });

            optionsBox.getChildren().add(optionCard);
        }
        
        // Fade in animation
        FadeTransition fade = new FadeTransition(Duration.millis(400), container);
        fade.setFromValue(0.5);
        fade.setToValue(1);
        fade.play();

        // Feedback container
        feedbackContainer = new VBox(10);
        feedbackContainer.setStyle("-fx-padding: 0;");

        // Update submit button disabled state based on lock
        if (submitAnswerButton != null) {
            submitAnswerButton.setDisable(answerLocked.get(currentQuestionIndex));
        }

        container.getChildren().addAll(questionLabel, questionText, new Separator(), optionsBox, feedbackContainer);
    }

    private Button createNavButton(String text, String color) {
        Button button = new Button(text);
        button.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; " +
                       "-fx-font-size: 13; -fx-font-weight: bold; -fx-padding: 10 20; " +
                       "-fx-background-radius: 8; -fx-cursor: hand;");
        
        // Hover animation
        button.setOnMouseEntered(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(150), button);
            st.setToX(1.05);
            st.setToY(1.05);
            st.play();
        });
        
        button.setOnMouseExited(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(150), button);
            st.setToX(1.0);
            st.setToY(1.0);
            st.play();
        });
        
        return button;
    }
    
    private void updateTopBar(HBox topBar) {
        Label questionCountLabel = (Label) topBar.lookup("#questionCountLabel");
        if (questionCountLabel != null) {
            questionCountLabel.setText("📊 " + (currentQuestionIndex + 1) + "/" + quiz.getQuestions().size());
            
            // Pulse animation
            ScaleTransition pulse = new ScaleTransition(Duration.millis(200), questionCountLabel);
            pulse.setToX(1.1);
            pulse.setToY(1.1);
            pulse.setAutoReverse(true);
            pulse.setCycleCount(2);
            pulse.play();
        }
    }

    private void startTimer(HBox topBar) {
        Label timerLabel = (Label) topBar.lookup("#timerLabel");
        timer = new Timer();
        
        final boolean hasTimeLimit = quiz.getTimeLimitMinutes() > 0;
        final long timeLimitMillis = quiz.getTimeLimitMinutes() * 60 * 1000L;
        
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                long elapsedMillis = System.currentTimeMillis() - startTime;
                long elapsedSeconds = elapsedMillis / 1000;
                
                if (hasTimeLimit) {
                    long remainingMillis = timeLimitMillis - elapsedMillis;
                    if (remainingMillis <= 0) {
                        // Time's up!
                        javafx.application.Platform.runLater(() -> {
                            timer.cancel();
                            showTimeUpAndSubmit();
                        });
                        return;
                    }
                    
                    long remainingSeconds = remainingMillis / 1000;
                    long minutes = remainingSeconds / 60;
                    long seconds = remainingSeconds % 60;
                    String timeStr = "⏱️ Time Left: %02d:%02d".formatted(minutes, seconds);
                    
                    // Change color when time is running out (< 1 minute)
                    final String color = minutes == 0 ? "#e74c3c" : "#fff";
                    javafx.application.Platform.runLater(() -> {
                        timerLabel.setText(timeStr);
                        timerLabel.setStyle("-fx-font-size: 15; -fx-text-fill: " + color + "; -fx-font-weight: bold; " +
                                           "-fx-background-color: rgba(0,0,0,0.2); -fx-padding: 8 15; -fx-background-radius: 20;");
                    });
                } else {
                    // No time limit - show elapsed time
                    long minutes = elapsedSeconds / 60;
                    long seconds = elapsedSeconds % 60;
                    String timeStr = "⏱️ Time: %02d:%02d".formatted(minutes, seconds);
                    javafx.application.Platform.runLater(() -> timerLabel.setText(timeStr));
                }
            }
        }, 0, 1000);
    }
    
    private void showTimeUpAndSubmit() {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("⏰ Time's Up!");
        alert.setHeaderText("Quiz Time Limit Reached");
        alert.setContentText("The time limit for this quiz has been reached. Your quiz will be automatically submitted.");
        alert.getDialogPane().setStyle("-fx-font-size: 13;");
        alert.showAndWait();
        
        // Get the primary stage from any node
        Stage primaryStage = (Stage) alert.getOwner();
        if (primaryStage != null) {
            submitQuiz(primaryStage);
        }
    }

    private void submitQuiz(Stage primaryStage) {
        if (timer != null) {
            timer.cancel();
        }

        // Calculate score
        int score = 0;
        for (int i = 0; i < quiz.getQuestions().size(); i++) {
            Question question = quiz.getQuestions().get(i);
            if (userAnswers.get(i) >= 0 && question.getCorrectAnswers().contains(userAnswers.get(i))) {
                score++;
            }
        }

        long timeSpentSeconds = (System.currentTimeMillis() - startTime) / 1000;

        // Record attempt
        int attemptId = attemptService.recordAttempt(
            currentUser.getUserId(),
            quiz.getQuizId(),
            score,
            quiz.getQuestions().size(),
            (int) timeSpentSeconds
        );

        logger.info("Quiz submitted: User={}, Quiz={}, Score={}", currentUser.getUserId(), quiz.getQuizId(), score);

        // Show result
        showQuizResult(score, quiz.getQuestions().size(), (int) timeSpentSeconds, primaryStage);
    }

    private void showQuizResult(int score, int total, int timeSpent, Stage primaryStage) {
        Dialog<Void> resultDialog = new Dialog<>();
        resultDialog.setTitle("🎉 Quiz Completed");
        resultDialog.setHeaderText(null);

        VBox content = new VBox(20);
        content.setPadding(new Insets(40));
        content.setAlignment(Pos.CENTER);
        content.setStyle("-fx-background-color: linear-gradient(to bottom, #667eea 0%, #764ba2 100%); " +
                        "-fx-background-radius: 15;");

        double percentage = (double) score / total * 100;

        Label titleLabel = new Label("Quiz Results");
        titleLabel.setStyle("-fx-font-size: 26; -fx-font-weight: bold; -fx-text-fill: white;");

        VBox scoreCard = new VBox(15);
        scoreCard.setAlignment(Pos.CENTER);
        scoreCard.setPadding(new Insets(25));
        scoreCard.setStyle("-fx-background-color: white; -fx-background-radius: 15; " +
                          "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 20, 0, 0, 5);");

        Label scoreLabel = new Label("🎯 Score: %d / %d".formatted(score, total));
        scoreLabel.setStyle("-fx-font-size: 28; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        Label percentageLabel = new Label("%.1f%%".formatted(percentage));
        percentageLabel.setStyle("-fx-font-size: 48; -fx-font-weight: bold; -fx-text-fill: #667eea;");

        Label timeLabel = new Label("⏱️ Time: %d:%02d".formatted(timeSpent / 60, timeSpent % 60));
        timeLabel.setStyle("-fx-font-size: 16; -fx-text-fill: #7f8c8d;");

        Label feedbackLabel = new Label();
        if (percentage >= 80) {
            feedbackLabel.setText("🌟 Excellent Work!");
            feedbackLabel.setStyle("-fx-font-size: 20; -fx-font-weight: bold; -fx-text-fill: #27ae60; " +
                                  "-fx-background-color: #d4edda; -fx-padding: 10 20; -fx-background-radius: 20;");
        } else if (percentage >= 60) {
            feedbackLabel.setText("👍 Good Job!");
            feedbackLabel.setStyle("-fx-font-size: 20; -fx-font-weight: bold; -fx-text-fill: #f39c12; " +
                                  "-fx-background-color: #fff3cd; -fx-padding: 10 20; -fx-background-radius: 20;");
        } else {
            feedbackLabel.setText("💪 Keep Practicing!");
            feedbackLabel.setStyle("-fx-font-size: 20; -fx-font-weight: bold; -fx-text-fill: #e74c3c; " +
                                  "-fx-background-color: #f8d7da; -fx-padding: 10 20; -fx-background-radius: 20;");
        }

        scoreCard.getChildren().addAll(scoreLabel, percentageLabel, timeLabel, new Separator(), feedbackLabel);
        
        // Add animations
        FadeTransition fade = new FadeTransition(Duration.millis(600), content);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.play();
        
        ScaleTransition scale = new ScaleTransition(Duration.millis(600), percentageLabel);
        scale.setFromX(0.5);
        scale.setFromY(0.5);
        scale.setToX(1);
        scale.setToY(1);
        scale.play();

        content.getChildren().addAll(titleLabel, scoreCard);

        resultDialog.getDialogPane().setContent(content);
        resultDialog.getDialogPane().setStyle("-fx-background-color: transparent;");
        resultDialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        resultDialog.setOnCloseRequest(e -> primaryStage.close());
        resultDialog.showAndWait();
    }

    private boolean confirmExit() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Exit Quiz");
        alert.setHeaderText("Are you sure you want to exit?");
        alert.setContentText("Your progress will not be saved.");
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }

    private void showAnswerFeedback(VBox container) {
        feedbackContainer.getChildren().clear();
        answerSubmitted = true;
        
        Question question = quiz.getQuestions().get(currentQuestionIndex);
        int selectedAnswer = userAnswers.get(currentQuestionIndex);
        
        // Debug logging
        System.out.println("=== Answer Validation Debug ===");
        System.out.println("Question: " + question.getQuestionText());
        System.out.println("Selected answer index: " + selectedAnswer);
        System.out.println("Correct answer indices: " + question.getCorrectAnswers());
        System.out.println("Options count: " + question.getOptions().size());
        for (int i = 0; i < question.getOptions().size(); i++) {
            System.out.println("Option " + i + ": " + question.getOptions().get(i));
        }
        
        boolean isCorrect = question.getCorrectAnswers().contains(selectedAnswer);
        System.out.println("Is answer correct: " + isCorrect);
        System.out.println("==============================");
        
        // Create feedback card
        VBox feedbackCard = new VBox(10);
        feedbackCard.setPadding(new Insets(20));
        feedbackCard.setStyle("-fx-background-radius: 10; " +
                             "-fx-border-radius: 10; " +
                             "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 10, 0, 0, 2);");
        feedbackCard.setAlignment(Pos.TOP_LEFT);
        
        // Result label with icon
        Label resultLabel = new Label();
        String resultText;
        String bgColor;
        
        if (isCorrect) {
            resultLabel.setText("✓ Correct!");
            resultLabel.setStyle("-fx-font-size: 20; -fx-font-weight: bold; -fx-text-fill: white; " +
                                "-fx-padding: 10 20;");
            bgColor = "#27ae60";
            resultText = "Great job! You selected the right answer.";
        } else {
            resultLabel.setText("✗ Incorrect");
            resultLabel.setStyle("-fx-font-size: 20; -fx-font-weight: bold; -fx-text-fill: white; " +
                                "-fx-padding: 10 20;");
            bgColor = "#e74c3c";
            resultText = "Not quite right. See the correct answer below.";
        }
        
        feedbackCard.setStyle(feedbackCard.getStyle() + "-fx-background-color: " + bgColor + ";");
        
        Label messageLabel = new Label(resultText);
        messageLabel.setStyle("-fx-font-size: 14; -fx-text-fill: white; -fx-wrap-text: true;");
        messageLabel.setWrapText(true);
        
        feedbackCard.getChildren().addAll(resultLabel, messageLabel);
        
        // Show correct answer explanation section
        Separator sep1 = new Separator();
        sep1.setStyle("-fx-background-color: rgba(255,255,255,0.3);");
        
        Label explanationTitle = new Label("ℹ️ Understanding the Answer:");
        explanationTitle.setStyle("-fx-font-size: 14; -fx-text-fill: white; -fx-font-weight: bold; " +
                                 "-fx-padding: 10 0 5 0;");
        
        // Correct answer display
        Label correctAnswerLabel = new Label("Correct Answer:");
        correctAnswerLabel.setStyle("-fx-font-size: 13; -fx-text-fill: rgba(255,255,255,0.9); -fx-font-weight: bold;");
        
        String[] optionLetters = {"A", "B", "C", "D"};
        for (int correctIndex : question.getCorrectAnswers()) {
            if (correctIndex >= 0 && correctIndex < question.getOptions().size()) {
                HBox correctAnswerBox = new HBox(10);
                correctAnswerBox.setAlignment(Pos.CENTER_LEFT);
                correctAnswerBox.setPadding(new Insets(8, 0, 8, 0));
                
                Label letterLabel = new Label(optionLetters[correctIndex]);
                letterLabel.setStyle("-fx-font-size: 13; -fx-font-weight: bold; -fx-text-fill: " + bgColor + "; " +
                                    "-fx-background-color: white; -fx-min-width: 28; -fx-min-height: 28; " +
                                    "-fx-alignment: center; -fx-background-radius: 50;");
                
                Label answerTextLabel = new Label(question.getOptions().get(correctIndex));
                answerTextLabel.setStyle("-fx-font-size: 13; -fx-text-fill: white; -fx-wrap-text: true;");
                answerTextLabel.setWrapText(true);
                
                correctAnswerBox.getChildren().addAll(letterLabel, answerTextLabel);
                feedbackCard.getChildren().addAll(sep1, correctAnswerLabel, correctAnswerBox);
            }
        }
        
        // Add explanation section
        if (question.getExplanation() != null && !question.getExplanation().trim().isEmpty()) {
            Separator sep2 = new Separator();
            sep2.setStyle("-fx-background-color: rgba(255,255,255,0.3);");
            
            feedbackCard.getChildren().add(sep2);
            feedbackCard.getChildren().add(explanationTitle);
            
            // Create explanation text box
            Label explanationContent = new Label(question.getExplanation());
            explanationContent.setStyle("-fx-font-size: 12; -fx-text-fill: rgba(255,255,255,0.95); " +
                                       "-fx-wrap-text: true; -fx-padding: 10; " +
                                       "-fx-background-color: rgba(0,0,0,0.2); " +
                                       "-fx-background-radius: 6;");
            explanationContent.setWrapText(true);
            
            feedbackCard.getChildren().add(explanationContent);
        } else if (!isCorrect) {
            // Add default explanation for incorrect answers when no custom explanation is available
            Separator sep2 = new Separator();
            sep2.setStyle("-fx-background-color: rgba(255,255,255,0.3);");
            
            feedbackCard.getChildren().add(sep2);
            feedbackCard.getChildren().add(explanationTitle);
            
            Label defaultExplanation = new Label("The correct answer has been highlighted above. " +
                                                "Try to understand why this option is right and why your selection was incorrect.");
            defaultExplanation.setStyle("-fx-font-size: 12; -fx-text-fill: rgba(255,255,255,0.95); " +
                                       "-fx-wrap-text: true; -fx-padding: 10; " +
                                       "-fx-background-color: rgba(0,0,0,0.2); " +
                                       "-fx-background-radius: 6;");
            defaultExplanation.setWrapText(true);
            
            feedbackCard.getChildren().add(defaultExplanation);
        } else {
            // Add positive reinforcement for correct answers
            Separator sep2 = new Separator();
            sep2.setStyle("-fx-background-color: rgba(255,255,255,0.3);");
            
            feedbackCard.getChildren().add(sep2);
            feedbackCard.getChildren().add(explanationTitle);
            
            Label explanation = new Label(question.getExplanation() != null ? 
                                         question.getExplanation() : 
                                         "Well done! You have chosen the correct answer. This demonstrates your understanding of the concept.");
            explanation.setStyle("-fx-font-size: 12; -fx-text-fill: rgba(255,255,255,0.95); " +
                                "-fx-wrap-text: true; -fx-padding: 10; " +
                                "-fx-background-color: rgba(0,0,0,0.2); " +
                                "-fx-background-radius: 6;");
            explanation.setWrapText(true);
            
            feedbackCard.getChildren().add(explanation);
        }
        
        // Add animation
        FadeTransition fade = new FadeTransition(Duration.millis(400), feedbackCard);
        fade.setFromValue(0);
        fade.setToValue(1);
        
        ScaleTransition scale = new ScaleTransition(Duration.millis(400), feedbackCard);
        scale.setFromX(0.9);
        scale.setFromY(0.9);
        scale.setToX(1);
        scale.setToY(1);
        
        ParallelTransition pt = new ParallelTransition(fade, scale);
        pt.play();
        
        feedbackContainer.getChildren().add(feedbackCard);
    }
}
