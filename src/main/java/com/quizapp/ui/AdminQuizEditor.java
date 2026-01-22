package com.quizapp.ui;

import com.quizapp.model.User;
import com.quizapp.service.QuizService;
import com.quizapp.service.QuestionService;
import com.quizapp.util.ValidationUtil;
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

/**
 * Admin interface for creating and editing quizzes.
 */
public class AdminQuizEditor {
    private static final Logger logger = LoggerFactory.getLogger(AdminQuizEditor.class);
    private User currentUser;
    private QuizService quizService = new QuizService();
    private QuestionService questionService = new QuestionService();
    private int currentQuizId = -1;
    private int questionCount = 0;
    private Button addQuestionButton;

    public AdminQuizEditor(User user) {
        this.currentUser = user;
    }

    @SuppressWarnings("unchecked")
    public void showCreateMode(Stage primaryStage) {
        primaryStage.setTitle("Create New Quiz");
        
        // Set responsive window size based on screen dimensions
        javafx.geometry.Rectangle2D screenBounds = javafx.stage.Screen.getPrimary().getVisualBounds();
        double screenWidth = screenBounds.getWidth();
        double screenHeight = screenBounds.getHeight();
        
        // Adaptive sizing for admin editor - works on various screen sizes
        double minWidth = screenWidth < 1400 ? 700 : 900;
        double minHeight = screenHeight < 800 ? 600 : 700;
        double windowWidth = Math.max(minWidth, Math.min(1300, screenWidth * 0.7));
        double windowHeight = Math.max(minHeight, Math.min(1000, screenHeight * 0.85));
        
        primaryStage.setWidth(windowWidth);
        primaryStage.setHeight(windowHeight);
        primaryStage.centerOnScreen();
        
        // Make window resizable with adaptive constraints
        primaryStage.setResizable(true);
        primaryStage.setMinWidth(Math.min(minWidth, screenWidth * 0.9));
        primaryStage.setMinHeight(Math.min(minHeight, screenHeight * 0.9));
        primaryStage.setMaxWidth(screenWidth * 0.95);
        primaryStage.setMaxHeight(screenHeight * 0.95);

        VBox root = new VBox(10);
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background: linear-gradient(to bottom, #f5f7fa 0%, #e9ecef 100%)");

        // Quiz details section
        VBox quizDetailsSection = createQuizDetailsSection();

        // Questions section
        VBox questionsSection = createQuestionsSection(primaryStage);

        root.getChildren().addAll(
            new Label("Create New Quiz"),
            quizDetailsSection,
            new Separator(),
            questionsSection
        );

        ScrollPane scrollPane = new ScrollPane(root);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: linear-gradient(to bottom, #f5f7fa 0%, #e9ecef 100%);");

        Scene scene = new Scene(scrollPane);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private VBox createQuizDetailsSection() {
        VBox section = new VBox(15);
        section.setPadding(new Insets(20));
        section.setStyle("-fx-background-color: white; -fx-background-radius: 12; " +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 3);");

        Label sectionTitle = new Label("✨ Quiz Details");
        sectionTitle.setStyle("-fx-font-size: 18; -fx-font-weight: bold; -fx-text-fill: white; " +
                             "-fx-background-color: linear-gradient(to right, #667eea, #764ba2); " +
                             "-fx-padding: 12 20; -fx-background-radius: 8;");

        Label titleLabel = new Label("Quiz Title:");
        titleLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 13; -fx-text-fill: #2c3e50;");
        TextField titleField = new TextField();
        titleField.setPromptText("📝 Enter an engaging quiz title");
        titleField.setStyle("-fx-font-size: 13; -fx-padding: 10; -fx-background-radius: 6; " +
                           "-fx-border-color: #dcdde1; -fx-border-radius: 6;");
        titleField.setId("quizTitle");

        Label descriptionLabel = new Label("Description:");
        descriptionLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 13; -fx-text-fill: #2c3e50;");
        TextArea descriptionArea = new TextArea();
        descriptionArea.setPromptText("📝 Describe what this quiz is about");
        descriptionArea.setPrefRowCount(3);
        descriptionArea.setWrapText(true);
        descriptionArea.setStyle("-fx-font-size: 13; -fx-padding: 10; -fx-background-radius: 6; " +
                                 "-fx-border-color: #dcdde1; -fx-border-radius: 6;");
        descriptionArea.setId("quizDescription");

        Label topicLabel = new Label("Topic:");
        topicLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 13; -fx-text-fill: #2c3e50;");
        ComboBox<String> topicCombo = new ComboBox<>();
        topicCombo.getItems().addAll("Java", "Python", "JavaScript", "Database", "General Knowledge", "Science", "History");
        topicCombo.setPromptText("🎯 Select or enter a topic");
        topicCombo.setEditable(true);
        topicCombo.setStyle("-fx-font-size: 13; -fx-padding: 5;");
        topicCombo.setId("quizTopic");

        Label timeLimitLabel = new Label("Time Limit (minutes):");
        timeLimitLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 13; -fx-text-fill: #2c3e50;");
        Spinner<Integer> timeLimitSpinner = new Spinner<>(0, 180, 0, 5);
        timeLimitSpinner.setEditable(true);
        timeLimitSpinner.setPrefWidth(150);
        timeLimitSpinner.setStyle("-fx-font-size: 13;");
        timeLimitSpinner.setId("timeLimit");
        Label timeLimitHint = new Label("⏱️ Set to 0 for no time limit");
        timeLimitHint.setStyle("-fx-font-size: 11; -fx-text-fill: #7f8c8d; -fx-font-style: italic;");

        Button createButton = new Button("✨ Create Quiz");
        createButton.setPrefWidth(180);
        createButton.setPrefHeight(40);
        createButton.setStyle("-fx-background-color: linear-gradient(to right, #667eea, #764ba2); " +
                             "-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14; " +
                             "-fx-background-radius: 8; -fx-cursor: hand;");
        
        // Hover effect
        createButton.setOnMouseEntered(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(100), createButton);
            st.setToX(1.05);
            st.setToY(1.05);
            st.play();
        });
        createButton.setOnMouseExited(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(100), createButton);
            st.setToX(1.0);
            st.setToY(1.0);
            st.play();
        });
        
        createButton.setOnAction(e -> {
            String title = titleField.getText().trim();
            String description = descriptionArea.getText().trim();
            String topic = topicCombo.getValue();
            int timeLimit = timeLimitSpinner.getValue();

            if (!ValidationUtil.isValidQuizTitle(title)) {
                showAlert("Invalid quiz title. Please use 3-100 characters.");
                return;
            }

            if (ValidationUtil.isEmpty(topic)) {
                showAlert("Please select or enter a topic.");
                return;
            }

            logger.info("Attempting to create quiz: title='{}', topic='{}', timeLimit={}min, createdBy={}", 
                title, topic, timeLimit, currentUser.getUserId());
            
            currentQuizId = quizService.createQuiz(title, description, topic, timeLimit, currentUser.getUserId());
            if (currentQuizId > 0) {
                String timeLimitMsg = timeLimit > 0 ? "\n⏱️ Time Limit: " + timeLimit + " minutes" : "\n⏱️ No time limit";
                showSuccessAlert("✅ Quiz created successfully!\nQuiz ID: " + currentQuizId + timeLimitMsg + "\n\nYou can now add questions.");
                createButton.setDisable(true);
                titleField.setDisable(true);
                descriptionArea.setDisable(true);
                topicCombo.setDisable(true);
                timeLimitSpinner.setDisable(true);
                questionCount = 0;
                // Notify listeners that quiz was created
                onQuizCreated();
            } else {
                logger.error("Failed to create quiz - returned ID: {}", currentQuizId);
                showAlert("❌ Failed to create quiz. Check the console logs for details.");
            }
        });

        section.getChildren().addAll(
            sectionTitle,
            titleLabel, titleField,
            descriptionLabel, descriptionArea,
            topicLabel, topicCombo,
            timeLimitLabel, timeLimitSpinner, timeLimitHint,
            createButton
        );

        return section;
    }

    private VBox createQuestionsSection(Stage primaryStage) {
        VBox section = new VBox(15);
        section.setPadding(new Insets(20));
        section.setStyle("-fx-background-color: white; -fx-background-radius: 12; " +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 3);");

        Label questionsLabel = new Label("❓ Add Questions");
        questionsLabel.setStyle("-fx-font-size: 18; -fx-font-weight: bold; -fx-text-fill: white; " +
                               "-fx-background-color: linear-gradient(to right, #f093fb, #f5576c); " +
                               "-fx-padding: 12 20; -fx-background-radius: 8;");

        Label questionTextLabel = new Label("Question Text:");
        questionTextLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 13; -fx-text-fill: #2c3e50;");
        TextArea questionTextArea = new TextArea();
        questionTextArea.setPromptText("❓ Enter your question here");
        questionTextArea.setPrefRowCount(3);
        questionTextArea.setWrapText(true);
        questionTextArea.setStyle("-fx-font-size: 13; -fx-padding: 10; -fx-background-radius: 6; " +
                                  "-fx-border-color: #dcdde1; -fx-border-radius: 6;");
        questionTextArea.setId("questionText");

        // Add explanation field
        Label explanationLabel = new Label("📚 Explanation (Optional):");
        explanationLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 13; -fx-text-fill: #2c3e50;");
        TextArea explanationTextArea = new TextArea();
        explanationTextArea.setPromptText("📚 Enter explanation for the correct answer (helps students understand)");
        explanationTextArea.setPrefRowCount(2);
        explanationTextArea.setWrapText(true);
        explanationTextArea.setStyle("-fx-font-size: 13; -fx-padding: 10; -fx-background-radius: 6; " +
                                     "-fx-border-color: #b3e5fc; -fx-border-radius: 6;");
        explanationTextArea.setId("explanation");

        VBox optionsBox = new VBox(10);
        optionsBox.setStyle("-fx-background-color: #f8f9fa; -fx-border-color: #dee2e6; " +
                           "-fx-border-radius: 8; -fx-padding: 15; -fx-background-radius: 8;");

        Label optionsLabel = new Label("📋 Answer Options:");
        optionsLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 13; -fx-text-fill: #2c3e50;");

        // Create 4 option fields with checkboxes for correct answers
        TextField[] optionFields = new TextField[4];
        CheckBox[] correctBoxes = new CheckBox[4];
        String[] optionLetters = {"A", "B", "C", "D"};

        for (int i = 0; i < 4; i++) {
            HBox optionRow = new HBox(10);
            optionRow.setAlignment(Pos.CENTER_LEFT);
            
            Label optionLabel = new Label(optionLetters[i]);
            optionLabel.setStyle("-fx-font-size: 14; -fx-font-weight: bold; -fx-text-fill: white; " +
                                "-fx-background-color: #667eea; -fx-min-width: 30; -fx-min-height: 30; " +
                                "-fx-alignment: center; -fx-background-radius: 50;");

            optionFields[i] = new TextField();
            optionFields[i].setPromptText("Option " + (i + 1));
            optionFields[i].setPrefWidth(350);
            optionFields[i].setStyle("-fx-font-size: 13; -fx-padding: 8; -fx-background-radius: 6;");
            optionFields[i].setId("option" + i);

            correctBoxes[i] = new CheckBox("✓ Correct");
            correctBoxes[i].setStyle("-fx-font-size: 12; -fx-font-weight: bold;");
            correctBoxes[i].setId("correct" + i);

            optionRow.getChildren().addAll(optionLabel, optionFields[i], correctBoxes[i]);
            optionsBox.getChildren().add(optionRow);
        }

        Button addQuestionButton = new Button("➕ Add Question");
        addQuestionButton.setPrefHeight(40);
        addQuestionButton.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; " +
                                   "-fx-font-weight: bold; -fx-font-size: 14; -fx-padding: 10 25; " +
                                   "-fx-background-radius: 8; -fx-cursor: hand;");
        addQuestionButton.setDisable(true);
        this.addQuestionButton = addQuestionButton;  // Store reference
        
        // Hover effect
        addQuestionButton.setOnMouseEntered(e -> {
            if (!addQuestionButton.isDisabled()) {
                ScaleTransition st = new ScaleTransition(Duration.millis(100), addQuestionButton);
                st.setToX(1.05);
                st.setToY(1.05);
                st.play();
            }
        });
        addQuestionButton.setOnMouseExited(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(100), addQuestionButton);
            st.setToX(1.0);
            st.setToY(1.0);
            st.play();
        });
        
        addQuestionButton.setOnAction(e -> {
            if (currentQuizId <= 0) {
                showAlert("⚠️ Please create a quiz first.");
                return;
            }

            String questionText = questionTextArea.getText().trim();
            if (!ValidationUtil.isValidQuestionText(questionText)) {
                showAlert("⚠️ Invalid question text.");
                return;
            }

            String explanation = explanationTextArea.getText().trim();
            int qId = questionService.createQuestion(currentQuizId, questionText, ++questionCount, 
                                                    explanation.isEmpty() ? null : explanation);
            if (qId > 0) {
                for (int i = 0; i < 4; i++) {
                    String optionText = optionFields[i].getText().trim();
                    if (!ValidationUtil.isEmpty(optionText)) {
                        questionService.addOption(qId, optionText, i, correctBoxes[i].isSelected());
                    }
                }

                showSuccessAlert("✅ Question added successfully!\nTotal questions: " + questionCount);
                questionTextArea.clear();
                explanationTextArea.clear();
                for (int i = 0; i < 4; i++) {
                    optionFields[i].clear();
                    correctBoxes[i].setSelected(false);
                }
            } else {
                showAlert("❌ Failed to add question.");
            }
        });

        Button finishButton = new Button("✓ Finish & Close");
        finishButton.setPrefHeight(40);
        finishButton.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; " +
                             "-fx-font-weight: bold; -fx-font-size: 14; -fx-padding: 10 25; " +
                             "-fx-background-radius: 8; -fx-cursor: hand;");
        finishButton.setOnAction(e -> primaryStage.close());

        HBox buttonBox = new HBox(15);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.getChildren().addAll(addQuestionButton, finishButton);

        section.getChildren().addAll(
            questionsLabel,
            questionTextLabel, questionTextArea,
            explanationLabel, explanationTextArea,
            optionsLabel, optionsBox,
            buttonBox
        );

        return section;
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("⚠️ Warning");
        alert.setHeaderText(null);
        alert.setContentText(message);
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

    private void onQuizCreated() {
        if (addQuestionButton != null) {
            addQuestionButton.setDisable(false);
        }
    }
}
