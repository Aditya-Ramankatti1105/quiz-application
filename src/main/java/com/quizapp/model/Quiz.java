package com.quizapp.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Quiz model class representing a quiz containing multiple questions.
 */
public class Quiz {
    private int quizId;
    private String title;
    private String description;
    private String topic;
    private int timeLimitMinutes; // 0 means no time limit
    private int createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<Question> questions;
    private int questionCount; // For display purposes when questions aren't loaded

    /**
     * Constructor for creating a new Quiz
     */
    public Quiz(int quizId, String title, String description, String topic, int createdBy) {
        this.quizId = quizId;
        this.title = title;
        this.description = description;
        this.topic = topic;
        this.createdBy = createdBy;
        this.createdAt = LocalDateTime.now();
        this.questions = new ArrayList<>();
    }

    // Getters and Setters
    public int getQuizId() {
        return quizId;
    }

    public void setQuizId(int quizId) {
        this.quizId = quizId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getTopic() {
        return topic;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }

    public int getTimeLimitMinutes() {
        return timeLimitMinutes;
    }

    public void setTimeLimitMinutes(int timeLimitMinutes) {
        this.timeLimitMinutes = timeLimitMinutes;
    }

    public int getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(int createdBy) {
        this.createdBy = createdBy;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public List<Question> getQuestions() {
        return questions;
    }

    public void setQuestions(List<Question> questions) {
        this.questions = questions;
    }

    public void addQuestion(Question question) {
        this.questions.add(question);
    }

    public int getQuestionCount() {
        // If questions are loaded, return their count; otherwise return stored count
        return questions.size() > 0 ? questions.size() : questionCount;
    }
    
    public void setQuestionCount(int questionCount) {
        this.questionCount = questionCount;
    }

    @Override
    public String toString() {
        return "Quiz{" +
                "quizId=" + quizId +
                ", title='" + title + '\'' +
                ", topic='" + topic + '\'' +
                ", questionCount=" + questions.size() +
                '}';
    }
}
