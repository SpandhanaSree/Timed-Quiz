
package com.quiz.backend.quiz;

import java.util.List;

public class QuizQuestion {

    private int id;
    private String question;
    private List<String> options;
    private int correctIndex;

    public QuizQuestion(int id, String question, List<String> options, int correctIndex) {
        this.id = id;
        this.question = question;
        this.options = options;
        this.correctIndex = correctIndex;
    }

    public int getId() {
        return id;
    }

    public String getQuestion() {
        return question;
    }

    public List<String> getOptions() {
        return options;
    }

    public int getCorrectIndex() {
        return correctIndex;
    }
}
