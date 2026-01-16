package com.quizapp.ui;

import com.quizapp.model.User;
import com.quizapp.model.Quiz;
import com.quizapp.model.Question;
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
    private long startTime;
    private Timer timer;
    private Button nextButton;
    private Button submitButton;

    public QuizTakingScreen(User user, Quiz quiz) {
        this.currentUser = user;
        this.quiz = quiz;
        this.userAnswers = new ArrayList<>();
        for (int i = 0; i < quiz.getQuestions().size(); i++) {
            userAnswers.add(-1);
        }
    }

    public void show(Stage primaryStage) {
        primaryStage.setTitle("Quiz - " + quiz.getTitle());
        primaryStage.setWidth(900);
        primaryStage.setHeight(700);
        primaryStage.centerOnScreen();

        startTime = System.currentTimeMillis();

        VBox root = new VBox();
        root.setStyle("-fx-background-color: #ecf0f1;");

        // Top bar with quiz title and timer
        HBox topBar = createTopBar(primaryStage);
        root.getChildren().add(topBar);

        // Question content
        VBox questionContainer = new VBox();
        questionContainer.setPadding(new Insets(20));
        VBox.setVgrow(questionContainer, javafx.scene.layout.Priority.ALWAYS);

        // Navigation bar
        HBox navBar = createNavigationBar(primaryStage, questionContainer, topBar);
        root.getChildren().add(navBar);

        displayQuestion(questionContainer);

        Scene scene = new Scene(root);
        primaryStage.setScene(scene);
        primaryStage.show();

        // Start timer
        startTimer(topBar);
    }

    private HBox createTopBar(Stage primaryStage) {
        HBox topBar = new HBox();
        topBar.setPadding(new Insets(15));
        topBar.setStyle("-fx-background-color: #3498db; -fx-border-color: #2980b9;");
        topBar.setSpacing(10);
        topBar.setAlignment(Pos.CENTER_LEFT);

        Label quizTitle = new Label(quiz.getTitle());
        quizTitle.setStyle("-fx-font-size: 18; -fx-font-weight: bold; -fx-text-fill: white;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, javafx.scene.layout.Priority.ALWAYS);

        Label timerLabel = new Label("Time: 00:00");
        timerLabel.setStyle("-fx-font-size: 14; -fx-text-fill: white; -fx-font-weight: bold;");
        timerLabel.setId("timerLabel");

        Label questionCountLabel = new Label((currentQuestionIndex + 1) + "/" + quiz.getQuestions().size());
        questionCountLabel.setStyle("-fx-font-size: 14; -fx-text-fill: white;");
        questionCountLabel.setId("questionCountLabel");

        topBar.getChildren().addAll(quizTitle, spacer, questionCountLabel, timerLabel);

        return topBar;
    }

    private HBox createNavigationBar(Stage primaryStage, VBox questionContainer, HBox topBar) {
        HBox navBar = new HBox();
        navBar.setPadding(new Insets(10));
        navBar.setStyle("-fx-background-color: #ecf0f1; -fx-border-color: #bdc3c7;");
        navBar.setSpacing(10);
        navBar.setAlignment(Pos.CENTER);

        Button prevButton = new Button("< Previous");
        prevButton.setStyle("-fx-padding: 8; -fx-font-size: 12;");
        prevButton.setDisable(currentQuestionIndex == 0);
        prevButton.setOnAction(e -> {
            currentQuestionIndex--;
            prevButton.setDisable(currentQuestionIndex == 0);
            nextButton.setDisable(false);
            submitButton.setDisable(currentQuestionIndex != quiz.getQuestions().size() - 1);
            displayQuestion(questionContainer);
            updateTopBar(topBar);
        });

        nextButton = new Button("Next >");
        nextButton.setStyle("-fx-padding: 8; -fx-font-size: 12;");
        nextButton.setDisable(currentQuestionIndex == quiz.getQuestions().size() - 1);
        nextButton.setOnAction(e -> {
            currentQuestionIndex++;
            nextButton.setDisable(currentQuestionIndex == quiz.getQuestions().size() - 1);
            prevButton.setDisable(false);
            submitButton.setDisable(currentQuestionIndex != quiz.getQuestions().size() - 1);
            displayQuestion(questionContainer);
            updateTopBar(topBar);
        });

        submitButton = new Button("Submit Quiz");
        submitButton.setStyle("-fx-padding: 8; -fx-font-size: 12; -fx-background-color: #27ae60; -fx-text-fill: white;");
        submitButton.setDisable(currentQuestionIndex != quiz.getQuestions().size() - 1);
        submitButton.setOnAction(e -> submitQuiz(primaryStage));

        Button exitButton = new Button("Exit");
        exitButton.setStyle("-fx-padding: 8; -fx-font-size: 12; -fx-background-color: #e74c3c; -fx-text-fill: white;");
        exitButton.setOnAction(e -> {
            if (confirmExit()) {
                primaryStage.close();
            }
        });

        navBar.getChildren().addAll(prevButton, nextButton, new Separator(), submitButton, exitButton);

        return navBar;
    }

    private void displayQuestion(VBox container) {
        container.getChildren().clear();
        container.setSpacing(15);

        Question question = quiz.getQuestions().get(currentQuestionIndex);

        Label questionLabel = new Label(question.getQuestionNumber() + ". " + question.getQuestionText());
        questionLabel.setStyle("-fx-font-size: 16; -fx-font-weight: bold; -fx-wrap-text: true;");
        questionLabel.setWrapText(true);

        VBox optionsBox = new VBox(10);

        ToggleGroup group = new ToggleGroup();
        for (int i = 0; i < question.getOptions().size(); i++) {
            final int optionIndex = i;
            RadioButton option = new RadioButton(question.getOptions().get(i));
            option.setStyle("-fx-font-size: 13;");
            option.setToggleGroup(group);
            option.setUserData(i);

            if (userAnswers.get(currentQuestionIndex) == i) {
                option.setSelected(true);
            }

            option.setOnAction(e -> userAnswers.set(currentQuestionIndex, optionIndex));

            optionsBox.getChildren().add(option);
        }

        container.getChildren().addAll(questionLabel, new Separator(), optionsBox);
    }

    private void updateTopBar(HBox topBar) {
        Label questionCountLabel = (Label) topBar.lookup("#questionCountLabel");
        if (questionCountLabel != null) {
            questionCountLabel.setText((currentQuestionIndex + 1) + "/" + quiz.getQuestions().size());
        }
    }

    private void startTimer(HBox topBar) {
        Label timerLabel = (Label) topBar.lookup("#timerLabel");
        timer = new Timer();
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                long elapsedSeconds = (System.currentTimeMillis() - startTime) / 1000;
                long minutes = elapsedSeconds / 60;
                long seconds = elapsedSeconds % 60;
                String timeStr = String.format("Time: %02d:%02d", minutes, seconds);
                javafx.application.Platform.runLater(() -> timerLabel.setText(timeStr));
            }
        }, 0, 1000);
    }

    private void submitQuiz(Stage primaryStage) {
        timer.cancel();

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
        resultDialog.setTitle("Quiz Submitted");
        resultDialog.setHeaderText("Your Results");

        VBox content = new VBox(15);
        content.setPadding(new Insets(30));
        content.setAlignment(Pos.CENTER);

        double percentage = (double) score / total * 100;

        Label scoreLabel = new Label(String.format("Score: %d / %d", score, total));
        scoreLabel.setStyle("-fx-font-size: 24; -fx-font-weight: bold;");

        Label percentageLabel = new Label(String.format("Percentage: %.1f%%", percentage));
        percentageLabel.setStyle("-fx-font-size: 18;");

        Label timeLabel = new Label(String.format("Time Spent: %d:%02d", timeSpent / 60, timeSpent % 60));
        timeLabel.setStyle("-fx-font-size: 14;");

        Label feedbackLabel = new Label();
        feedbackLabel.setStyle("-fx-font-size: 14; -fx-font-weight: bold;");
        if (percentage >= 80) {
            feedbackLabel.setText("Excellent!");
            feedbackLabel.setStyle("-fx-font-size: 14; -fx-font-weight: bold; -fx-text-fill: #27ae60;");
        } else if (percentage >= 60) {
            feedbackLabel.setText("Good!");
            feedbackLabel.setStyle("-fx-font-size: 14; -fx-font-weight: bold; -fx-text-fill: #f39c12;");
        } else {
            feedbackLabel.setText("Need more practice!");
            feedbackLabel.setStyle("-fx-font-size: 14; -fx-font-weight: bold; -fx-text-fill: #e74c3c;");
        }

        content.getChildren().addAll(scoreLabel, percentageLabel, timeLabel, feedbackLabel);

        resultDialog.getDialogPane().setContent(content);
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
}
