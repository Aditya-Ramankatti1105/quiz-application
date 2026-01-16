package com.quizapp.model;

import java.time.LocalDateTime;

/**
 * QuizAttempt model class representing a user's attempt at a quiz.
 */
public class QuizAttempt {
    private int attemptId;
    private int userId;
    private int quizId;
    private int score;
    private int totalQuestions;
    private LocalDateTime attemptDate;
    private int timeSpentSeconds;

    /**
     * Constructor for creating a new QuizAttempt
     */
    public QuizAttempt(int attemptId, int userId, int quizId, int score, 
                       int totalQuestions, int timeSpentSeconds) {
        this.attemptId = attemptId;
        this.userId = userId;
        this.quizId = quizId;
        this.score = score;
        this.totalQuestions = totalQuestions;
        this.timeSpentSeconds = timeSpentSeconds;
        this.attemptDate = LocalDateTime.now();
    }

    // Getters and Setters
    public int getAttemptId() {
        return attemptId;
    }

    public void setAttemptId(int attemptId) {
        this.attemptId = attemptId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getQuizId() {
        return quizId;
    }

    public void setQuizId(int quizId) {
        this.quizId = quizId;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public int getTotalQuestions() {
        return totalQuestions;
    }

    public void setTotalQuestions(int totalQuestions) {
        this.totalQuestions = totalQuestions;
    }

    public LocalDateTime getAttemptDate() {
        return attemptDate;
    }

    public void setAttemptDate(LocalDateTime attemptDate) {
        this.attemptDate = attemptDate;
    }

    public int getTimeSpentSeconds() {
        return timeSpentSeconds;
    }

    public void setTimeSpentSeconds(int timeSpentSeconds) {
        this.timeSpentSeconds = timeSpentSeconds;
    }

    /**
     * Get the percentage score
     */
    public double getPercentage() {
        if (totalQuestions == 0) {
            return 0;
        }
        return (double) score / totalQuestions * 100;
    }

    /**
     * Get the time spent formatted as MM:SS
     */
    public String getTimeSpentFormatted() {
        int minutes = timeSpentSeconds / 60;
        int seconds = timeSpentSeconds % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }

    @Override
    public String toString() {
        return "QuizAttempt{" +
                "attemptId=" + attemptId +
                ", userId=" + userId +
                ", quizId=" + quizId +
                ", score=" + score +
                "/" + totalQuestions +
                ", percentage=" + String.format("%.2f", getPercentage()) + "%" +
                '}';
    }
}
