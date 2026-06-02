package com.example.myapplication.data;

import java.util.ArrayList;
import java.util.List;

public class QuestionRepository {
    private final QuestionBank questionBank;

    public QuestionRepository(QuestionBank questionBank) {
        this.questionBank = questionBank;
    }

    public List<Question> getQuestions() {
        return questionBank.getQuestions();
    }

    // On retourne uniquement les questions d'une categorie
    public List<Question> getQuestionsByCategory(String category) {
        List<Question> all = questionBank.getQuestions();
        List<Question> filtered = new ArrayList<>();
        for (Question q : all) {
            if (q.getCategory().equals(category)) {
                filtered.add(q);
            }
        }
        return filtered;
    }
}