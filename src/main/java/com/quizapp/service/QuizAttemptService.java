package com.quizapp.service;

import com.quizapp.model.QuizAttempt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static com.quizapp.database.DatabaseConnection.getConnection;

/**
 * Service class for quiz attempt recording and retrieval.
 */
public class QuizAttemptService {
    private static final Logger logger = LoggerFactory.getLogger(QuizAttemptService.class);

    /**
     * Record a quiz attempt
     */
    public int recordAttempt(int userId, int quizId, int score, int totalQuestions, int timeSpentSeconds) {
        try (Connection conn = getConnection()) {
            // Insert the attempt
            try (PreparedStatement stmt = conn.prepareStatement(
                    "INSERT INTO quiz_attempts (user_id, quiz_id, score, total_questions, time_spent_seconds) VALUES (?, ?, ?, ?, ?)")) {

                stmt.setInt(1, userId);
                stmt.setInt(2, quizId);
                stmt.setInt(3, score);
                stmt.setInt(4, totalQuestions);
                stmt.setInt(5, timeSpentSeconds);
                stmt.executeUpdate();
            }

            // Get the generated ID using SQLite's last_insert_rowid()
            try (PreparedStatement idStmt = conn.prepareStatement("SELECT last_insert_rowid() as id");
                 ResultSet rs = idStmt.executeQuery()) {
                
                if (rs.next()) {
                    int attemptId = rs.getInt("id");
                    logger.info("Quiz attempt recorded: User={}, Quiz={}, Score={}", userId, quizId, score);
                    return attemptId;
                }
            }

        } catch (SQLException e) {
            logger.error("Error recording quiz attempt", e);
        }

        return -1;
    }

    /**
     * Record user's answer to a question in an attempt
     */
    public boolean recordAnswer(int attemptId, int questionId, int selectedOptionId, boolean isCorrect) {
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                 "INSERT INTO user_answers (attempt_id, question_id, selected_option_id, is_correct) VALUES (?, ?, ?, ?)")) {

            stmt.setInt(1, attemptId);
            stmt.setInt(2, questionId);
            stmt.setInt(3, selectedOptionId);
            stmt.setBoolean(4, isCorrect);

            stmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            logger.error("Error recording user answer", e);
        }

        return false;
    }

    /**
     * Get all attempts for a user
     */
    public List<QuizAttempt> getUserAttempts(int userId) {
        List<QuizAttempt> attempts = new ArrayList<>();

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                 "SELECT * FROM quiz_attempts WHERE user_id = ? ORDER BY attempt_date DESC")) {

            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                QuizAttempt attempt = new QuizAttempt(
                    rs.getInt("attempt_id"),
                    rs.getInt("user_id"),
                    rs.getInt("quiz_id"),
                    rs.getInt("score"),
                    rs.getInt("total_questions"),
                    rs.getInt("time_spent_seconds")
                );
                attempts.add(attempt);
            }

        } catch (SQLException e) {
            logger.error("Error retrieving user attempts: {}", userId, e);
        }

        return attempts;
    }

    /**
     * Get all attempts for a specific quiz
     */
    public List<QuizAttempt> getQuizAttempts(int quizId) {
        List<QuizAttempt> attempts = new ArrayList<>();

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                 "SELECT * FROM quiz_attempts WHERE quiz_id = ? ORDER BY attempt_date DESC")) {

            stmt.setInt(1, quizId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                QuizAttempt attempt = new QuizAttempt(
                    rs.getInt("attempt_id"),
                    rs.getInt("user_id"),
                    rs.getInt("quiz_id"),
                    rs.getInt("score"),
                    rs.getInt("total_questions"),
                    rs.getInt("time_spent_seconds")
                );
                attempts.add(attempt);
            }

        } catch (SQLException e) {
            logger.error("Error retrieving quiz attempts: {}", quizId, e);
        }

        return attempts;
    }

    /**
     * Get leaderboard for a specific quiz
     */
    public List<Object[]> getQuizLeaderboard(int quizId, int limit) {
        List<Object[]> leaderboard = new ArrayList<>();

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                 "SELECT u.username, qa.score, qa.total_questions, qa.attempt_date, " +
                 "CAST(ROUND(CAST(qa.score AS FLOAT) / qa.total_questions * 100, 2) AS TEXT) as percentage " +
                 "FROM quiz_attempts qa " +
                 "JOIN users u ON qa.user_id = u.user_id " +
                 "WHERE qa.quiz_id = ? " +
                 "ORDER BY qa.score DESC, qa.attempt_date ASC " +
                 "LIMIT ?")) {

            stmt.setInt(1, quizId);
            stmt.setInt(2, limit);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Object[] row = {
                    rs.getString("username"),
                    rs.getInt("score"),
                    rs.getInt("total_questions"),
                    rs.getDouble(5), // percentage
                    rs.getTimestamp("attempt_date")
                };
                leaderboard.add(row);
            }

        } catch (SQLException e) {
            logger.error("Error retrieving quiz leaderboard: {}", quizId, e);
        }

        return leaderboard;
    }

    /**
     * Get overall leaderboard
     */
    public List<Object[]> getOverallLeaderboard(int limit) {
        List<Object[]> leaderboard = new ArrayList<>();

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                 "SELECT u.username, COUNT(qa.attempt_id) as attempts, " +
                 "SUM(qa.score) as total_score, AVG(CAST(qa.score AS FLOAT) / qa.total_questions * 100) as avg_percentage " +
                 "FROM quiz_attempts qa " +
                 "JOIN users u ON qa.user_id = u.user_id " +
                 "GROUP BY u.user_id " +
                 "ORDER BY total_score DESC " +
                 "LIMIT ?")) {

            stmt.setInt(1, limit);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                Object[] row = {
                    rs.getString("username"),
                    rs.getInt("attempts"),
                    rs.getInt("total_score"),
                    rs.getDouble("avg_percentage")
                };
                leaderboard.add(row);
            }

        } catch (SQLException e) {
            logger.error("Error retrieving overall leaderboard", e);
        }

        return leaderboard;
    }

    /**
     * Get attempt by ID
     */
    public QuizAttempt getAttemptById(int attemptId) {
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT * FROM quiz_attempts WHERE attempt_id = ?")) {

            stmt.setInt(1, attemptId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return new QuizAttempt(
                    rs.getInt("attempt_id"),
                    rs.getInt("user_id"),
                    rs.getInt("quiz_id"),
                    rs.getInt("score"),
                    rs.getInt("total_questions"),
                    rs.getInt("time_spent_seconds")
                );
            }

        } catch (SQLException e) {
            logger.error("Error retrieving attempt: {}", attemptId, e);
        }

        return null;
    }
}
