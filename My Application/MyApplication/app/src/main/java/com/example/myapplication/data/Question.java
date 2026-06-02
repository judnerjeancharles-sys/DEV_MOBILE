package com.example.myapplication.data;

import java.util.List;

public class Question {
    private String question;
    private List<String> choiceList;
    private int answerIndex;
    // on rajoute une categorie pour pouvoir filtrer
    private String category;

    public Question(String question, List<String> choiceList, int answerIndex, String category) {
        this.question = question;
        this.choiceList = choiceList;
        this.answerIndex = answerIndex;
        this.category = category;
    }

    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }

    public List<String> getChoiceList() { return choiceList; }
    public void setChoiceList(List<String> choiceList) { this.choiceList = choiceList; }

    public int getAnswerIndex() { return answerIndex; }
    public void setAnswerIndex(int answerIndex) { this.answerIndex = answerIndex; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
}