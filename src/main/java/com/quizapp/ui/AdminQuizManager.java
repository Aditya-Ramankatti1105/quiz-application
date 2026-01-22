package com.quizapp.ui;

import com.quizapp.model.Quiz;
import com.quizapp.service.QuizService;
import javafx.animation.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * Admin interface for managing existing quizzes.
 */
public class AdminQuizManager {
    private static final Logger logger = LoggerFactory.getLogger(AdminQuizManager.class);
    private QuizService quizService = new QuizService();
    private static final String PRIMARY_COLOR = "#3498db";
    private static final String SECONDARY_COLOR = "#2c3e50";
    private static final String ACCENT_COLOR = "#e74c3c";
    private static final String SUCCESS_COLOR = "#27ae60";
    private static final String WARNING_COLOR = "#f39c12";

    @SuppressWarnings("unchecked")
    public void show(Stage primaryStage) {
        primaryStage.setTitle("📋 Manage Quizzes");
        
        // Set responsive window size based on screen dimensions
        javafx.geometry.Rectangle2D screenBounds = javafx.stage.Screen.getPrimary().getVisualBounds();
        double screenWidth = screenBounds.getWidth();
        double screenHeight = screenBounds.getHeight();
        
        // Adaptive sizing for quiz manager - works on different displays
        double minWidth = screenWidth < 1400 ? 750 : 900;
        double minHeight = screenHeight < 800 ? 550 : 600;
        double windowWidth = Math.max(minWidth, Math.min(1400, screenWidth * 0.75));
        double windowHeight = Math.max(minHeight, Math.min(1000, screenHeight * 0.85));
        
        primaryStage.setWidth(windowWidth);
        primaryStage.setHeight(windowHeight);
        primaryStage.centerOnScreen();
        
        // Make window resizable with adaptive constraints
        primaryStage.setResizable(true);
        primaryStage.setMinWidth(minWidth);
        primaryStage.setMinHeight(minHeight);
        primaryStage.setMaxWidth(screenWidth * 0.95);
        primaryStage.setMaxHeight(screenHeight * 0.95);

        VBox root = new VBox(20);
        root.setPadding(new Insets(25));
        root.setStyle("-fx-background: linear-gradient(to bottom, #f5f7fa 0%, #e9ecef 100%);");

        // Header
        VBox header = new VBox(10);
        header.setStyle("-fx-background-color: linear-gradient(to right, #667eea, #764ba2); " +
                       "-fx-padding: 20; -fx-background-radius: 12; " +
                       "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 10, 0, 0, 3);");
        
        Label title = new Label("📋 Quiz Management");
        title.setStyle("-fx-font-size: 24; -fx-font-weight: bold; -fx-text-fill: white;");
        
        Label subtitle = new Label("View, edit and manage all quizzes");
        subtitle.setStyle("-fx-font-size: 14; -fx-text-fill: rgba(255,255,255,0.9);");
        
        header.getChildren().addAll(title, subtitle);

        // Quizzes list with action buttons
        VBox listCard = new VBox(15);
        listCard.setPadding(new Insets(20));
        listCard.setStyle("-fx-background-color: white; -fx-background-radius: 12; " +
                         "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 3);");
        VBox.setVgrow(listCard, Priority.ALWAYS);
        
        Label listTitle = new Label("📊 All Quizzes");
        listTitle.setStyle("-fx-font-size: 16; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        
        ListView<Quiz> quizListView = new ListView<>();
        quizListView.setPrefHeight(380);
        quizListView.setStyle("-fx-control-inner-background: #f8f9fa; " +
                             "-fx-font-size: 13; -fx-border-color: #dee2e6; " +
                             "-fx-border-radius: 8; -fx-background-radius: 8;");
        VBox.setVgrow(quizListView, Priority.ALWAYS);

        loadQuizzes(quizListView);
        
        // Custom cell factory for better display
        quizListView.setCellFactory(param -> new ListCell<Quiz>() {
            @Override
            protected void updateItem(Quiz item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    VBox card = new VBox(5);
                    card.setPadding(new Insets(12));
                    card.setStyle("-fx-background-color: white; -fx-background-radius: 8; " +
                                 "-fx-border-color: #e0e0e0; -fx-border-radius: 8; -fx-border-width: 1;");
                    
                    Label titleLabel = new Label("📝 " + item.getTitle());
                    titleLabel.setStyle("-fx-font-size: 14; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
                    
                    HBox metaBox = new HBox(15);
                    metaBox.setAlignment(Pos.CENTER_LEFT);
                    
                    Label topicLabel = new Label("🎯 " + item.getTopic());
                    topicLabel.setStyle("-fx-font-size: 11; -fx-text-fill: #667eea; " +
                                       "-fx-background-color: #f0f3ff; -fx-padding: 3 8; -fx-background-radius: 10;");
                    
                    Label questionsLabel = new Label("❓ " + item.getQuestionCount() + " questions");
                    questionsLabel.setStyle("-fx-font-size: 11; -fx-text-fill: #7f8c8d;");
                    
                    metaBox.getChildren().addAll(topicLabel, questionsLabel);
                    card.getChildren().addAll(titleLabel, metaBox);
                    
                    setGraphic(card);
                    setText(null);
                    setStyle("-fx-background-color: transparent;");
                }
            }
        });
        
        listCard.getChildren().addAll(listTitle, quizListView);

        // Action buttons
        HBox buttonBox = new HBox(12);
        buttonBox.setAlignment(Pos.CENTER);
        
        Button editButton = new Button("✏️ Edit Selected");
        editButton.setPrefWidth(150);
        editButton.setPrefHeight(45);
        editButton.setStyle(getActionButtonStyle(PRIMARY_COLOR));
        editButton.setOnAction(e -> {
            Quiz selected = quizListView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                editQuiz(selected, quizListView);
            } else {
                showAlert("⚠️ Please select a quiz to edit.");
            }
        });
        addHoverEffect(editButton);

        Button deleteButton = new Button("🗑️ Delete Selected");
        deleteButton.setPrefWidth(150);
        deleteButton.setPrefHeight(45);
        deleteButton.setStyle(getActionButtonStyle(ACCENT_COLOR));
        deleteButton.setOnAction(e -> {
            Quiz selected = quizListView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                if (confirmDelete()) {
                    if (quizService.deleteQuiz(selected.getQuizId())) {
                        showSuccessAlert("✅ Quiz deleted successfully!");
                        loadQuizzes(quizListView);
                    } else {
                        showAlert("❌ Failed to delete quiz.");
                    }
                }
            } else {
                showAlert("⚠️ Please select a quiz to delete.");
            }
        });
        addHoverEffect(deleteButton);
        
        Button refreshButton = new Button("🔄 Refresh");
        refreshButton.setPrefWidth(120);
        refreshButton.setPrefHeight(45);
        refreshButton.setStyle(getActionButtonStyle(SUCCESS_COLOR));
        refreshButton.setOnAction(e -> loadQuizzes(quizListView));
        addHoverEffect(refreshButton);

        buttonBox.getChildren().addAll(editButton, deleteButton, refreshButton);

        root.getChildren().addAll(header, listCard, buttonBox);
        
        // Fade in animation
        FadeTransition fade = new FadeTransition(Duration.millis(400), root);
        fade.setFromValue(0);
        fade.setToValue(1);
        fade.play();

        Scene scene = new Scene(root);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void editQuiz(Quiz quiz, ListView<Quiz> quizListView) {
        Stage editStage = new Stage();
        editStage.setTitle("✏️ Edit Quiz - " + quiz.getTitle());
        editStage.setWidth(600);
        editStage.setHeight(500);
        editStage.centerOnScreen();

        VBox root = new VBox(15);
        root.setPadding(new Insets(25));
        root.setStyle("-fx-background-color: #f5f6fa;");

        // Header
        Label headerLabel = new Label("✏️ Edit Quiz Details");
        headerLabel.setStyle("-fx-font-size: 20; -fx-font-weight: bold; -fx-text-fill: " + SECONDARY_COLOR + ";");

        // Form fields
        VBox formCard = new VBox(15);
        formCard.setPadding(new Insets(20));
        formCard.setStyle("-fx-background-color: white; -fx-background-radius: 10; " +
                         "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 8, 0, 0, 2);");

        // Title
        Label titleLabel = new Label("📝 Quiz Title");
        titleLabel.setStyle("-fx-font-size: 12; -fx-font-weight: bold; -fx-text-fill: " + SECONDARY_COLOR + ";");
        TextField titleField = new TextField(quiz.getTitle());
        titleField.setStyle(getTextFieldStyle());
        titleField.setPrefHeight(40);

        // Description
        Label descLabel = new Label("📄 Description");
        descLabel.setStyle("-fx-font-size: 12; -fx-font-weight: bold; -fx-text-fill: " + SECONDARY_COLOR + ";");
        TextArea descArea = new TextArea(quiz.getDescription());
        descArea.setStyle(getTextAreaStyle());
        descArea.setPrefHeight(100);
        descArea.setWrapText(true);

        // Topic
        Label topicLabel = new Label("🎯 Topic");
        topicLabel.setStyle("-fx-font-size: 12; -fx-font-weight: bold; -fx-text-fill: " + SECONDARY_COLOR + ";");
        TextField topicField = new TextField(quiz.getTopic());
        topicField.setStyle(getTextFieldStyle());
        topicField.setPrefHeight(40);

        formCard.getChildren().addAll(
            titleLabel, titleField,
            descLabel, descArea,
            topicLabel, topicField
        );

        // Buttons
        HBox buttonBox = new HBox(12);
        buttonBox.setAlignment(Pos.CENTER);

        Button saveButton = new Button("💾 Save Changes");
        saveButton.setPrefWidth(150);
        saveButton.setPrefHeight(40);
        saveButton.setStyle(getActionButtonStyle(SUCCESS_COLOR));
        saveButton.setOnAction(e -> {
            String newTitle = titleField.getText().trim();
            String newDesc = descArea.getText().trim();
            String newTopic = topicField.getText().trim();

            if (newTitle.isEmpty() || newTopic.isEmpty()) {
                showAlert("⚠️ Title and Topic cannot be empty.");
                return;
            }

            if (quizService.updateQuiz(quiz.getQuizId(), newTitle, newDesc, newTopic)) {
                showSuccessAlert("✅ Quiz updated successfully!");
                loadQuizzes(quizListView);
                editStage.close();
            } else {
                showAlert("❌ Failed to update quiz.");
            }
        });
        addHoverEffect(saveButton);

        Button cancelButton = new Button("✕ Cancel");
        cancelButton.setPrefWidth(150);
        cancelButton.setPrefHeight(40);
        cancelButton.setStyle(getActionButtonStyle(SECONDARY_COLOR));
        cancelButton.setOnAction(e -> editStage.close());
        addHoverEffect(cancelButton);

        buttonBox.getChildren().addAll(saveButton, cancelButton);

        root.getChildren().addAll(headerLabel, formCard, buttonBox);

        Scene scene = new Scene(root);
        editStage.setScene(scene);
        editStage.show();
    }

    private void loadQuizzes(ListView<Quiz> listView) {
        listView.getItems().clear();
        List<Quiz> quizzes = quizService.getAllQuizzes();
        listView.getItems().addAll(quizzes);
    }

    private String getActionButtonStyle(String color) {
        return "-fx-background-color: " + color + "; " +
               "-fx-text-fill: white; " +
               "-fx-font-weight: bold; " +
               "-fx-font-size: 13; " +
               "-fx-background-radius: 8; " +
               "-fx-cursor: hand; " +
               "-fx-padding: 10 20;";
    }

    private String getTextFieldStyle() {
        return "-fx-font-size: 13; " +
               "-fx-padding: 10; " +
               "-fx-background-radius: 6; " +
               "-fx-border-color: #dee2e6; " +
               "-fx-border-radius: 6; " +
               "-fx-border-width: 1;";
    }

    private String getTextAreaStyle() {
        return "-fx-font-size: 13; " +
               "-fx-padding: 10; " +
               "-fx-background-radius: 6; " +
               "-fx-border-color: #dee2e6; " +
               "-fx-border-radius: 6; " +
               "-fx-border-width: 1;";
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

    private boolean confirmDelete() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("⚠️ Confirm Delete");
        alert.setHeaderText("Delete Quiz?");
        alert.setContentText("Are you sure you want to delete this quiz? This action cannot be undone.");
        alert.getDialogPane().setStyle("-fx-font-size: 13;");
        var result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("⚠️ Warning");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.getDialogPane().setStyle("-fx-font-size: 13;");
        alert.showAndWait();
    }
    
    private void showSuccessAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("✅ Success");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.getDialogPane().setStyle("-fx-font-size: 13;");
        alert.showAndWait();
    }
}
