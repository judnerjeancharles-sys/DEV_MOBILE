package com.example.myapplication.ui.quizz;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.myapplication.data.Question;
import com.example.myapplication.data.QuestionRepository;

import java.util.Collections;
import java.util.List;

public class QuizzViewModel extends ViewModel {
    private QuestionRepository questionRepository;
    private List<Question> questions;
    private int currentQuestionIndex = 0;

    MutableLiveData<Question> currentQuestion = new MutableLiveData<>();
    MutableLiveData<Integer> score = new MutableLiveData<>(0);
    MutableLiveData<Boolean> isLastQuestion = new MutableLiveData<>(false);

    public QuizzViewModel(QuestionRepository questionRepository) {
        this.questionRepository = questionRepository;
    }

    public void startQuiz(String category) {
        // On reset au cas ou on rejoue
        currentQuestionIndex = 0;
        score.setValue(0);
        isLastQuestion.setValue(false);

        questions = questionRepository.getQuestionsByCategory(category);
        Collections.shuffle(questions);

        if (questions.size() > 0) {
            currentQuestion.postValue(questions.get(0));
        }
    }

    public void nextQuestion() {
        int nextIndex = currentQuestionIndex + 1;
        if (nextIndex >= questions.size()) {
            return;
        } else if (nextIndex == questions.size() - 1) {
            isLastQuestion.postValue(true);
        }
        currentQuestionIndex = nextIndex;
        currentQuestion.postValue(questions.get(currentQuestionIndex));
    }

    public Boolean isAnswerValid(Integer answerIndex) {
        Question question = currentQuestion.getValue();
        boolean isValid = question != null && question.getAnswerIndex() == answerIndex;
        Integer currentScore = score.getValue();
        if (currentScore != null && isValid) {
            score.setValue(currentScore + 1);
        }
        return isValid;
    }

    public int getCurrentIndex() {
        return currentQuestionIndex;
    }

    public int getTotalQuestions() {
        if (questions == null) {
            return 0;
        }
        return questions.size();
    }
}