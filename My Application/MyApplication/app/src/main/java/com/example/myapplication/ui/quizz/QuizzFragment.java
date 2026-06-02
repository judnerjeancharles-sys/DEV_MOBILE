package com.example.myapplication.ui.quizz;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Vibrator;

import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;

import com.example.myapplication.R;
import com.example.myapplication.data.AppDatabase;
import com.example.myapplication.data.CompetitiveScore;
import com.example.myapplication.data.Question;
import com.example.myapplication.databinding.FragmentQuizzBinding;
import com.example.myapplication.injection.ViewModelFactory;
import com.example.myapplication.ui.randomfact.RandomFactFragment;

import java.util.Arrays;
import java.util.List;

public class QuizzFragment extends Fragment {

    private QuizzViewModel viewModel;
    private FragmentQuizzBinding binding;

    private String username;
    private String category;
    private String mode; // "chill" ou "chrono"
    private int categoryColor;

    // Pour le chrono
    private Handler handler;
    private Runnable timerRunnable;
    private int secondsRemaining;
    private long totalElapsedSeconds = 0;
    private long quizStartTime;
    private static final int SECONDS_PER_QUESTION = 15;

    public QuizzFragment() {
    }

    public static QuizzFragment newInstance(String username, String category, String mode) {
        QuizzFragment fragment = new QuizzFragment();
        Bundle args = new Bundle();
        args.putString("username", username);
        args.putString("category", category);
        args.putString("mode", mode);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d("Personal log", "Quizz Fragment onCreate()");
        if (getArguments() != null) {
            username = getArguments().getString("username", "");
            category = getArguments().getString("category", "Culture");
            mode = getArguments().getString("mode", "chill");
        }
        categoryColor = getCategoryColor(category);
        viewModel = new ViewModelProvider(this, ViewModelFactory.getInstance()).get(QuizzViewModel.class);
        handler = new Handler(Looper.getMainLooper());
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentQuizzBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.categoryLabel.setText(category.toUpperCase());
        binding.categoryLabel.setBackgroundTintList(android.content.res.ColorStateList.valueOf(categoryColor));

        // En mode chrono, on affiche le timer et on demarre le compteur global
        if (mode.equals("chrono")) {
            binding.timerText.setVisibility(View.VISIBLE);
            quizStartTime = System.currentTimeMillis();
        } else {
            binding.timerText.setVisibility(View.GONE);
        }

        viewModel.startQuiz(category);

        viewModel.currentQuestion.observe(getViewLifecycleOwner(), new Observer<Question>() {
            @Override
            public void onChanged(Question question) {
                updateQuestion(question);
                updateProgress();
                if (mode.equals("chrono")) {
                    startTimerForQuestion();
                }
            }
        });

        binding.answer1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                updateAnswer(binding.answer1, 0);
            }
        });
        binding.answer2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                updateAnswer(binding.answer2, 1);
            }
        });
        binding.answer3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                updateAnswer(binding.answer3, 2);
            }
        });
        binding.answer4.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                updateAnswer(binding.answer4, 3);
            }
        });

        viewModel.isLastQuestion.observe(getViewLifecycleOwner(), new Observer<Boolean>() {
            @Override
            public void onChanged(Boolean isLastQuestion) {
                if (isLastQuestion) {
                    binding.next.setText("TERMINER");
                } else {
                    binding.next.setText("CONTINUER");
                }
            }
        });

        binding.next.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Boolean isLast = viewModel.isLastQuestion.getValue();
                if (isLast != null && isLast) {
                    saveBestScore();
                    if (mode.equals("chrono")) {
                        totalElapsedSeconds = (System.currentTimeMillis() - quizStartTime) / 1000;
                        saveScoreInDatabase();
                    }
                    displayResultDialog();
                } else {
                    viewModel.nextQuestion();
                    resetQuestion();
                }
            }
        });
    }

    private void startTimerForQuestion() {
        // On annule le timer precedent si on est sur une nouvelle question
        if (timerRunnable != null) {
            handler.removeCallbacks(timerRunnable);
        }
        secondsRemaining = SECONDS_PER_QUESTION;
        binding.timerText.setText(secondsRemaining + "s");

        timerRunnable = new Runnable() {
            @Override
            public void run() {
                secondsRemaining--;
                if (secondsRemaining <= 0) {
                    binding.timerText.setText("0s");
                    // Temps ecoule : on considere comme une mauvaise reponse
                    timeUp();
                } else {
                    binding.timerText.setText(secondsRemaining + "s");
                    handler.postDelayed(this, 1000);
                }
            }
        };
        handler.postDelayed(timerRunnable, 1000);
    }

    private void timeUp() {
        // On bloque les boutons et on affiche un message
        enableAllAnswers(false);
        binding.validityText.setText("Temps ecoule !");
        binding.validityText.setTextColor(Color.parseColor("#E32636"));
        binding.validityText.setVisibility(View.VISIBLE);
        binding.next.setVisibility(View.VISIBLE);
        vibrate();
    }

    private void vibrate() {
        if (getActivity() == null) return;
        Vibrator vibrator = (Vibrator) getActivity().getSystemService(Context.VIBRATOR_SERVICE);
        if (vibrator != null && vibrator.hasVibrator()) {
            vibrator.vibrate(200);
        }
    }

    private int getCategoryColor(String cat) {
        if (cat.equals("Guyane")) {
            return Color.parseColor("#00873B");
        } else if (cat.equals("Sciences")) {
            return Color.parseColor("#E32636");
        } else if (cat.equals("Sport")) {
            return Color.parseColor("#FF8800");
        } else {
            return Color.parseColor("#FFC800");
        }
    }

    private void updateQuestion(Question question) {
        binding.question.setText(question.getQuestion());
        binding.answer1.setText(question.getChoiceList().get(0));
        binding.answer2.setText(question.getChoiceList().get(1));
        binding.answer3.setText(question.getChoiceList().get(2));
        binding.answer4.setText(question.getChoiceList().get(3));
    }

    private void updateProgress() {
        int total = viewModel.getTotalQuestions();
        int current = viewModel.getCurrentIndex() + 1;
        binding.progress.setText("Question " + current + "/" + total);
        int percent = (int) ((current * 100.0) / total);
        binding.progressBar.setProgress(percent);
    }

    private void updateAnswer(Button button, Integer index) {
        // On arrete le timer des qu'une reponse est cliquee
        if (timerRunnable != null) {
            handler.removeCallbacks(timerRunnable);
        }
        showAnswerValidity(button, index);
        enableAllAnswers(false);
        binding.next.setVisibility(View.VISIBLE);
    }

    private void showAnswerValidity(Button button, Integer index) {
        Boolean isValid = viewModel.isAnswerValid(index);
        if (isValid) {
            button.setBackground(ContextCompat.getDrawable(requireContext(), R.drawable.btn_answer_correct));
            binding.validityText.setText("Bonne reponse, " + username + " !");
            binding.validityText.setTextColor(Color.parseColor("#00873B"));
        } else {
            button.setBackground(ContextCompat.getDrawable(requireContext(), R.drawable.btn_answer_wrong));
            binding.validityText.setText("Aie, pas la bonne...");
            binding.validityText.setTextColor(Color.parseColor("#E32636"));
            vibrate();
        }
        binding.validityText.setVisibility(View.VISIBLE);
    }

    private void resetQuestion() {
        List<Button> allAnswers = Arrays.asList(binding.answer1, binding.answer2, binding.answer3, binding.answer4);
        for (Button b : allAnswers) {
            b.setBackground(ContextCompat.getDrawable(requireContext(), R.drawable.btn_answer_default));
        }
        binding.validityText.setVisibility(View.INVISIBLE);
        enableAllAnswers(true);
    }

    private void enableAllAnswers(Boolean enable) {
        List<Button> allAnswers = Arrays.asList(binding.answer1, binding.answer2, binding.answer3, binding.answer4);
        for (Button b : allAnswers) {
            b.setEnabled(enable);
        }
    }

    private void saveBestScore() {
        if (getActivity() == null) return;
        SharedPreferences prefs = getActivity().getSharedPreferences("SuperQuizPrefs", Context.MODE_PRIVATE);
        int bestScore = prefs.getInt("bestScore_" + category, 0);
        Integer currentScore = viewModel.score.getValue();
        if (currentScore != null && currentScore > bestScore) {
            prefs.edit().putInt("bestScore_" + category, currentScore).apply();
        }
    }

    // Sauvegarde dans la BDD seulement si mode chrono
    private void saveScoreInDatabase() {
        if (getActivity() == null) return;
        final Integer score = viewModel.score.getValue();
        if (score == null) return;
        final int total = viewModel.getTotalQuestions();
        final Context ctx = getActivity().getApplicationContext();

        // Acces a la BDD obligatoirement dans un thread separe
        new Thread(new Runnable() {
            @Override
            public void run() {
                AppDatabase db = AppDatabase.getInstance(ctx);
                CompetitiveScore entry = new CompetitiveScore(
                        username,
                        category,
                        score,
                        total,
                        (int) totalElapsedSeconds,
                        System.currentTimeMillis()
                );
                db.scoreDao().insert(entry);
                Log.d("Personal log", "Score chrono sauvegarde en BDD");
            }
        }).start();
    }

    private void displayResultDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        builder.setTitle("Bravo " + username + " !");

        Integer score = viewModel.score.getValue();
        int total = viewModel.getTotalQuestions();

        StringBuilder message = new StringBuilder();
        if (score != null && score == total) {
            message.append("Score parfait : ").append(score).append("/").append(total).append(" !");
        } else if (score != null && score >= total / 2) {
            message.append("Bien joue : ").append(score).append("/").append(total);
        } else {
            message.append("Ton score : ").append(score).append("/").append(total).append(". Reessaie !");
        }
        if (mode.equals("chrono")) {
            message.append("\n\nTemps total : ").append(totalElapsedSeconds).append(" secondes");
            message.append("\nScore sauvegarde dans le classement.");
        }
        builder.setMessage(message.toString());

        builder.setPositiveButton("Continuer", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface dialog, int id) {
                goToRandomFactFragment();
            }
        });
        AlertDialog dialog = builder.create();
        dialog.show();
    }

    private void goToRandomFactFragment() {
        RandomFactFragment randomFactFragment = RandomFactFragment.newInstance(username, category);
        FragmentManager fragmentManager = getParentFragmentManager();
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        fragmentTransaction.replace(R.id.fragment_container_view, randomFactFragment).commit();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (handler != null && timerRunnable != null) {
            handler.removeCallbacks(timerRunnable);
        }
    }
}