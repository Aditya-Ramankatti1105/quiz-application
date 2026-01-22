package com.quizapp.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Question model class representing a multiple-choice question in a quiz.
 */
public class Question {
    private int questionId;
    private int quizId;
    private String questionText;
    private List<String> options;
    private List<Integer> correctAnswers; // indices of correct options
    private int questionNumber;
    private String explanation; // explanation for the correct answer

    /**
     * Constructor for creating a new Question
     */
    public Question(int questionId, int quizId, String questionText, int questionNumber) {
        this.questionId = questionId;
        this.quizId = quizId;
        this.questionText = questionText;
        this.questionNumber = questionNumber;
        this.options = new ArrayList<>();
        this.correctAnswers = new ArrayList<>();
    }

    // Getters and Setters
    public int getQuestionId() {
        return questionId;
    }

    public void setQuestionId(int questionId) {
        this.questionId = questionId;
    }

    public int getQuizId() {
        return quizId;
    }

    public void setQuizId(int quizId) {
        this.quizId = quizId;
    }

    public String getQuestionText() {
        return questionText;
    }

    public void setQuestionText(String questionText) {
        this.questionText = questionText;
    }

    public List<String> getOptions() {
        return options;
    }

    public void setOptions(List<String> options) {
        this.options = options;
    }

    public void addOption(String option) {
        this.options.add(option);
    }

    public List<Integer> getCorrectAnswers() {
        return correctAnswers;
    }

    public void setCorrectAnswers(List<Integer> correctAnswers) {
        this.correctAnswers = correctAnswers;
    }

    public void addCorrectAnswer(int optionIndex) {
        this.correctAnswers.add(optionIndex);
    }

    public int getQuestionNumber() {
        return questionNumber;
    }

    public void setQuestionNumber(int questionNumber) {
        this.questionNumber = questionNumber;
    }

    public String getExplanation() {
        return explanation;
    }

    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }

    /**
     * Check if the provided answer(s) is/are correct
     */
    public boolean isCorrect(List<Integer> userAnswers) {
        if (userAnswers.size() != correctAnswers.size()) {
            return false;
        }
        return userAnswers.stream().allMatch(correctAnswers::contains);
    }

    @Override
    public String toString() {
        return "Question{" +
                "questionId=" + questionId +
                ", questionText='" + questionText + '\'' +
                ", options=" + options.size() +
                ", correctAnswers=" + correctAnswers +
                '}';
    }
}
