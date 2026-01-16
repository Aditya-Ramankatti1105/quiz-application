package com.quizapp.ui;

import com.quizapp.service.QuizService;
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
 * Admin interface for managing existing quizzes.
 */
public class AdminQuizManager {
    private static final Logger logger = LoggerFactory.getLogger(AdminQuizManager.class);
    private QuizService quizService = new QuizService();

    public void show(Stage primaryStage) {
        primaryStage.setTitle("Manage Quizzes");
        primaryStage.setWidth(900);
        primaryStage.setHeight(600);
        primaryStage.centerOnScreen();

        VBox root = new VBox(10);
        root.setPadding(new Insets(20));

        Label title = new Label("Manage Quizzes");
        title.setStyle("-fx-font-size: 18; -fx-font-weight: bold;");

        // Quizzes list
        ListView<String> quizListView = new ListView<>();
        quizListView.setPrefHeight(400);

        loadQuizzes(quizListView);

        // Delete button
        Button deleteButton = new Button("Delete Selected Quiz");
        deleteButton.setStyle("-fx-padding: 10;");
        deleteButton.setOnAction(e -> {
            String selected = quizListView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                String[] parts = selected.split(" \\| ");
                if (parts.length > 0) {
                    // Extract quiz ID from display text
                    String quizIdStr = parts[0].split(": ")[1];
                    int quizId = Integer.parseInt(quizIdStr);
                    if (confirmDelete()) {
                        if (quizService.deleteQuiz(quizId)) {
                            showAlert("Quiz deleted successfully!");
                            loadQuizzes(quizListView);
                        } else {
                            showAlert("Failed to delete quiz.");
                        }
                    }
                }
            } else {
                showAlert("Please select a quiz to delete.");
            }
        });

        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.getChildren().add(deleteButton);

        root.getChildren().addAll(title, new Separator(), quizListView, buttonBox);

        Scene scene = new Scene(root);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void loadQuizzes(ListView<String> listView) {
        listView.getItems().clear();
        var quizzes = quizService.getAllQuizzes();
        for (var quiz : quizzes) {
            String displayText = String.format("ID: %d | %s | Topic: %s | Questions: %d",
                quiz.getQuizId(), quiz.getTitle(), quiz.getTopic(), quiz.getQuestionCount());
            listView.getItems().add(displayText);
        }
    }

    private boolean confirmDelete() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm Delete");
        alert.setHeaderText("Delete Quiz?");
        alert.setContentText("Are you sure you want to delete this quiz?");
        var result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Information");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
