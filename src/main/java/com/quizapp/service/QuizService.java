package com.quizapp.service;

import com.quizapp.model.Quiz;
import com.quizapp.model.Question;
import com.quizapp.util.ValidationUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static com.quizapp.database.DatabaseConnection.getConnection;

/**
 * Service class for quiz management operations.
 */
public class QuizService {
    private static final Logger logger = LoggerFactory.getLogger(QuizService.class);

    /**
     * Create a new quiz
     */
    public int createQuiz(String title, String description, String topic, int timeLimitMinutes, int createdBy) {
        if (!ValidationUtil.isValidQuizTitle(title)) {
            logger.warn("Invalid quiz title");
            return -1;
        }

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                 "INSERT INTO quizzes (title, description, topic, time_limit_minutes, created_by) VALUES (?, ?, ?, ?, ?)")) {

            stmt.setString(1, title);
            stmt.setString(2, description != null ? description : "");
            stmt.setString(3, topic);
            stmt.setInt(4, timeLimitMinutes);
            stmt.setInt(5, createdBy);

            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                // Get the last inserted ID using SQLite-specific approach
                try (Statement idStmt = conn.createStatement();
                     ResultSet idResult = idStmt.executeQuery("SELECT last_insert_rowid() as id")) {
                    if (idResult.next()) {
                        int quizId = idResult.getInt("id");
                        logger.info("Quiz created successfully with ID: {}", quizId);
                        return quizId;
                    }
                }
            }
            
            logger.error("Failed to create quiz or get generated ID");
            return -1;

        } catch (SQLException e) {
            logger.error("Error creating quiz: {} - {}", title, e.getMessage(), e);
            return -1;
        }
    }

    /**
     * Get quiz by ID with all questions and options
     */
    public Quiz getQuizById(int quizId) {
        Quiz quiz = null;
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT * FROM quizzes WHERE quiz_id = ?")) {

            stmt.setInt(1, quizId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                quiz = new Quiz(
                    rs.getInt("quiz_id"),
                    rs.getString("title"),
                    rs.getString("description"),
                    rs.getString("topic"),
                    rs.getInt("created_by")
                );
                quiz.setTimeLimitMinutes(rs.getInt("time_limit_minutes"));
            }

        } catch (SQLException e) {
            logger.error("Error retrieving quiz by ID: {}", quizId, e);
            return null;
        }
        
        // Load questions with a separate connection
        if (quiz != null) {
            try (Connection conn = getConnection()) {
                loadQuestionsForQuiz(conn, quiz);
                logger.info("Quiz retrieved with {} questions: {}", quiz.getQuestions().size(), quiz.getTitle());
            } catch (SQLException e) {
                logger.error("Error loading questions for quiz: {}", quizId, e);
            }
        }

        return quiz;
    }

    /**
     * Get all available quizzes
     */
    public List<Quiz> getAllQuizzes() {
        List<Quiz> quizzes = new ArrayList<>();

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            ResultSet rs = stmt.executeQuery("SELECT q.*, COUNT(qs.question_id) as question_count FROM quizzes q LEFT JOIN questions qs ON q.quiz_id = qs.quiz_id GROUP BY q.quiz_id ORDER BY q.created_at DESC");

            while (rs.next()) {
                Quiz quiz = new Quiz(
                    rs.getInt("quiz_id"),
                    rs.getString("title"),
                    rs.getString("description"),
                    rs.getString("topic"),
                    rs.getInt("created_by")
                );
                // Store question count for display purposes
                int questionCount = rs.getInt("question_count");
                quiz.setQuestionCount(questionCount);
                quizzes.add(quiz);
            }

            logger.info("Retrieved {} quizzes", quizzes.size());

        } catch (SQLException e) {
            logger.error("Error retrieving all quizzes", e);
        }

        return quizzes;
    }

    /**
     * Get quizzes by topic
     */
    public List<Quiz> getQuizzesByTopic(String topic) {
        List<Quiz> quizzes = new ArrayList<>();

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT q.*, COUNT(qs.question_id) as question_count FROM quizzes q LEFT JOIN questions qs ON q.quiz_id = qs.quiz_id WHERE q.topic = ? GROUP BY q.quiz_id ORDER BY q.created_at DESC")) {

            stmt.setString(1, topic);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Quiz quiz = new Quiz(
                    rs.getInt("quiz_id"),
                    rs.getString("title"),
                    rs.getString("description"),
                    rs.getString("topic"),
                    rs.getInt("created_by")
                );
                int questionCount = rs.getInt("question_count");
                quiz.setQuestionCount(questionCount);
                quizzes.add(quiz);
            }

        } catch (SQLException e) {
            logger.error("Error retrieving quizzes by topic: {}", topic, e);
        }

        return quizzes;
    }

    /**
     * Update quiz
     */
    public boolean updateQuiz(int quizId, String title, String description, String topic) {
        if (!ValidationUtil.isValidQuizTitle(title)) {
            logger.warn("Invalid quiz title for update");
            return false;
        }

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                 "UPDATE quizzes SET title = ?, description = ?, topic = ?, updated_at = ? WHERE quiz_id = ?")) {

            stmt.setString(1, title);
            stmt.setString(2, description);
            stmt.setString(3, topic);
            stmt.setTimestamp(4, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setInt(5, quizId);

            stmt.executeUpdate();
            logger.info("Quiz updated: {}", quizId);
            return true;

        } catch (SQLException e) {
            logger.error("Error updating quiz: {}", quizId, e);
        }

        return false;
    }

    /**
     * Delete quiz
     */
    public boolean deleteQuiz(int quizId) {
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement("DELETE FROM quizzes WHERE quiz_id = ?")) {

            stmt.setInt(1, quizId);
            stmt.executeUpdate();
            logger.info("Quiz deleted: {}", quizId);
            return true;

        } catch (SQLException e) {
            logger.error("Error deleting quiz: {}", quizId, e);
        }

        return false;
    }

    /**
     * Load questions for a quiz
     */
    private void loadQuestionsForQuiz(Connection conn, Quiz quiz) throws SQLException {
        try (PreparedStatement stmt = conn.prepareStatement(
                 "SELECT * FROM questions WHERE quiz_id = ? ORDER BY question_number")) {

            stmt.setInt(1, quiz.getQuizId());
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Question question = new Question(
                    rs.getInt("question_id"),
                    rs.getInt("quiz_id"),
                    rs.getString("question_text"),
                    rs.getInt("question_number")
                );
                
                // Load explanation
                String explanation = rs.getString("explanation");
                if (explanation != null) {
                    question.setExplanation(explanation);
                }

                // Load options for question
                loadOptionsForQuestion(conn, question);
                quiz.addQuestion(question);
            }
        }
    }

    /**
     * Load options for a question
     */
    private void loadOptionsForQuestion(Connection conn, Question question) throws SQLException {
        try (PreparedStatement stmt = conn.prepareStatement(
                 "SELECT * FROM options WHERE question_id = ? ORDER BY option_number")) {

            stmt.setInt(1, question.getQuestionId());
            ResultSet rs = stmt.executeQuery();

            int optionIndex = 0;
            while (rs.next()) {
                question.addOption(rs.getString("option_text"));
                if (rs.getBoolean("is_correct")) {
                    question.addCorrectAnswer(optionIndex);
                }
                optionIndex++;
            }
        }
    }

    /**
     * Get all topics
     */
    public List<String> getAllTopics() {
        List<String> topics = new ArrayList<>();

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            ResultSet rs = stmt.executeQuery("SELECT DISTINCT topic FROM quizzes ORDER BY topic");

            while (rs.next()) {
                topics.add(rs.getString("topic"));
            }

        } catch (SQLException e) {
            logger.error("Error retrieving all topics", e);
        }

        return topics;
    }
}
