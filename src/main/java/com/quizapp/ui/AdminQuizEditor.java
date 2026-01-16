package com.quizapp.ui;

import com.quizapp.model.User;
import com.quizapp.service.QuizService;
import com.quizapp.service.QuestionService;
import com.quizapp.util.ValidationUtil;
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

    public void showCreateMode(Stage primaryStage) {
        primaryStage.setTitle("Create New Quiz");
        primaryStage.setWidth(800);
        primaryStage.setHeight(600);
        primaryStage.centerOnScreen();

        VBox root = new VBox(10);
        root.setPadding(new Insets(20));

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

        Scene scene = new Scene(scrollPane);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private VBox createQuizDetailsSection() {
        VBox section = new VBox(10);

        Label titleLabel = new Label("Quiz Title:");
        titleLabel.setStyle("-fx-font-weight: bold;");
        TextField titleField = new TextField();
        titleField.setPromptText("Enter quiz title");
        titleField.setId("quizTitle");

        Label descriptionLabel = new Label("Description:");
        descriptionLabel.setStyle("-fx-font-weight: bold;");
        TextArea descriptionArea = new TextArea();
        descriptionArea.setPromptText("Enter quiz description");
        descriptionArea.setPrefRowCount(3);
        descriptionArea.setWrapText(true);
        descriptionArea.setId("quizDescription");

        Label topicLabel = new Label("Topic:");
        topicLabel.setStyle("-fx-font-weight: bold;");
        ComboBox<String> topicCombo = new ComboBox<>();
        topicCombo.getItems().addAll("Java", "Python", "JavaScript", "Database", "General Knowledge", "Science", "History");
        topicCombo.setEditable(true);
        topicCombo.setId("quizTopic");

        Button createButton = new Button("Create Quiz");
        createButton.setPrefWidth(150);
        createButton.setStyle("-fx-padding: 10;");
        createButton.setOnAction(e -> {
            String title = titleField.getText().trim();
            String description = descriptionArea.getText().trim();
            String topic = topicCombo.getValue();

            if (!ValidationUtil.isValidQuizTitle(title)) {
                showAlert("Invalid quiz title. Please use 3-100 characters.");
                return;
            }

            if (ValidationUtil.isEmpty(topic)) {
                showAlert("Please select or enter a topic.");
                return;
            }

            logger.info("Attempting to create quiz: title='{}', topic='{}', createdBy={}", 
                title, topic, currentUser.getUserId());
            
            currentQuizId = quizService.createQuiz(title, description, topic, currentUser.getUserId());
            if (currentQuizId > 0) {
                showAlert("Quiz created successfully! Quiz ID: " + currentQuizId);
                createButton.setDisable(true);
                titleField.setDisable(true);
                descriptionArea.setDisable(true);
                topicCombo.setDisable(true);
                questionCount = 0;
                // Notify listeners that quiz was created
                onQuizCreated();
            } else {
                logger.error("Failed to create quiz - returned ID: {}", currentQuizId);
                showAlert("Failed to create quiz. Check the console logs for details.");
            }
        });

        section.getChildren().addAll(
            titleLabel, titleField,
            descriptionLabel, descriptionArea,
            topicLabel, topicCombo,
            createButton
        );

        return section;
    }

    private VBox createQuestionsSection(Stage primaryStage) {
        VBox section = new VBox(10);

        Label questionsLabel = new Label("Add Questions");
        questionsLabel.setStyle("-fx-font-size: 14; -fx-font-weight: bold;");

        Label questionTextLabel = new Label("Question Text:");
        TextArea questionTextArea = new TextArea();
        questionTextArea.setPromptText("Enter question text");
        questionTextArea.setPrefRowCount(3);
        questionTextArea.setWrapText(true);
        questionTextArea.setId("questionText");

        VBox optionsBox = new VBox(8);
        optionsBox.setStyle("-fx-border-color: #cccccc; -fx-border-radius: 3; -fx-padding: 10;");

        Label optionsLabel = new Label("Options:");
        optionsLabel.setStyle("-fx-font-weight: bold;");

        // Create 4 option fields with checkboxes for correct answers
        TextField[] optionFields = new TextField[4];
        CheckBox[] correctBoxes = new CheckBox[4];

        for (int i = 0; i < 4; i++) {
            HBox optionRow = new HBox(5);
            optionRow.setAlignment(Pos.CENTER_LEFT);

            optionFields[i] = new TextField();
            optionFields[i].setPromptText("Option " + (i + 1));
            optionFields[i].setPrefWidth(400);
            optionFields[i].setId("option" + i);

            correctBoxes[i] = new CheckBox("Correct");
            correctBoxes[i].setId("correct" + i);

            optionRow.getChildren().addAll(optionFields[i], correctBoxes[i]);
            optionsBox.getChildren().add(optionRow);
        }

        Button addQuestionButton = new Button("Add Question");
        addQuestionButton.setStyle("-fx-padding: 10;");
        addQuestionButton.setDisable(true);
        this.addQuestionButton = addQuestionButton;  // Store reference
        addQuestionButton.setOnAction(e -> {
            if (currentQuizId <= 0) {
                showAlert("Please create a quiz first.");
                return;
            }

            String questionText = questionTextArea.getText().trim();
            if (!ValidationUtil.isValidQuestionText(questionText)) {
                showAlert("Invalid question text.");
                return;
            }

            int qId = questionService.createQuestion(currentQuizId, questionText, ++questionCount);
            if (qId > 0) {
                for (int i = 0; i < 4; i++) {
                    String optionText = optionFields[i].getText().trim();
                    if (!ValidationUtil.isEmpty(optionText)) {
                        questionService.addOption(qId, optionText, i, correctBoxes[i].isSelected());
                    }
                }

                showAlert("Question added successfully!");
                questionTextArea.clear();
                for (int i = 0; i < 4; i++) {
                    optionFields[i].clear();
                    correctBoxes[i].setSelected(false);
                }
            } else {
                showAlert("Failed to add question.");
            }
        });

        Button finishButton = new Button("Finish & Close");
        finishButton.setStyle("-fx-padding: 10; -fx-background-color: #27ae60; -fx-text-fill: white;");
        finishButton.setOnAction(e -> primaryStage.close());

        HBox buttonBox = new HBox(10);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.getChildren().addAll(addQuestionButton, finishButton);

        section.getChildren().addAll(
            questionsLabel,
            questionTextLabel, questionTextArea,
            optionsLabel, optionsBox,
            buttonBox
        );

        return section;
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Information");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void onQuizCreated() {
        if (addQuestionButton != null) {
            addQuestionButton.setDisable(false);
        }
    }
}
