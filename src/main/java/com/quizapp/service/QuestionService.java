package com.quizapp.service;

import com.quizapp.model.Question;
import com.quizapp.util.ValidationUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import static com.quizapp.database.DatabaseConnection.getConnection;

/**
 * Service class for question and option management.
 */
public class QuestionService {
    private static final Logger logger = LoggerFactory.getLogger(QuestionService.class);

    /**
     * Create a new question
     */
    public int createQuestion(int quizId, String questionText, int questionNumber) {
        return createQuestion(quizId, questionText, questionNumber, null);
    }

    /**
     * Create a new question with explanation
     */
    public int createQuestion(int quizId, String questionText, int questionNumber, String explanation) {
        if (!ValidationUtil.isValidQuestionText(questionText)) {
            logger.warn("Invalid question text");
            return -1;
        }

        try (Connection conn = getConnection()) {
            // Insert the question
            try (PreparedStatement stmt = conn.prepareStatement(
                    "INSERT INTO questions (quiz_id, question_text, question_number, explanation) VALUES (?, ?, ?, ?)")) {
                
                stmt.setInt(1, quizId);
                stmt.setString(2, questionText);
                stmt.setInt(3, questionNumber);
                stmt.setString(4, explanation);
                stmt.executeUpdate();
            }

            // Get the generated ID using SQLite's last_insert_rowid()
            try (PreparedStatement idStmt = conn.prepareStatement("SELECT last_insert_rowid() as id");
                 ResultSet rs = idStmt.executeQuery()) {
                
                if (rs.next()) {
                    int questionId = rs.getInt("id");
                    logger.info("Question created with ID: {}", questionId);
                    return questionId;
                }
            }

        } catch (SQLException e) {
            logger.error("Error creating question for quiz: {}", quizId, e);
        }

        return -1;
    }

    /**
     * Add option to a question
     */
    public boolean addOption(int questionId, String optionText, int optionNumber, boolean isCorrect) {
        if (!ValidationUtil.isValidOption(optionText)) {
            logger.warn("Invalid option text");
            return false;
        }

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                 "INSERT INTO options (question_id, option_text, option_number, is_correct) VALUES (?, ?, ?, ?)")) {

            stmt.setInt(1, questionId);
            stmt.setString(2, optionText);
            stmt.setInt(3, optionNumber);
            stmt.setBoolean(4, isCorrect);

            stmt.executeUpdate();
            logger.info("Option added to question: {}", questionId);
            return true;

        } catch (SQLException e) {
            logger.error("Error adding option to question: {}", questionId, e);
        }

        return false;
    }

    /**
     * Get question by ID
     */
    public Question getQuestionById(int questionId) {
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT * FROM questions WHERE question_id = ?")) {

            stmt.setInt(1, questionId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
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

                // Load options
                loadOptionsForQuestion(conn, question);

                return question;
            }

        } catch (SQLException e) {
            logger.error("Error retrieving question by ID: {}", questionId, e);
        }

        return null;
    }

    /**
     * Delete question
     */
    public boolean deleteQuestion(int questionId) {
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement("DELETE FROM questions WHERE question_id = ?")) {

            stmt.setInt(1, questionId);
            stmt.executeUpdate();
            logger.info("Question deleted: {}", questionId);
            return true;

        } catch (SQLException e) {
            logger.error("Error deleting question: {}", questionId, e);
        }

        return false;
    }

    /**
     * Update question text
     */
    public boolean updateQuestion(int questionId, String questionText) {
        if (!ValidationUtil.isValidQuestionText(questionText)) {
            logger.warn("Invalid question text for update");
            return false;
        }

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                 "UPDATE questions SET question_text = ? WHERE question_id = ?")) {

            stmt.setString(1, questionText);
            stmt.setInt(2, questionId);

            stmt.executeUpdate();
            logger.info("Question updated: {}", questionId);
            return true;

        } catch (SQLException e) {
            logger.error("Error updating question: {}", questionId, e);
        }

        return false;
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
}
