package com.example.myapplication.ui.category;

import android.graphics.Color;
import android.os.Bundle;

import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.example.myapplication.R;
import com.example.myapplication.databinding.FragmentCategoryBinding;
import com.example.myapplication.ui.leaderboard.LeaderBoardFragment;
import com.example.myapplication.ui.quizz.QuizzFragment;

public class CategoryFragment extends Fragment {

    private FragmentCategoryBinding binding;
    private String username;
    private String mode = "chill";

    public CategoryFragment() {
    }

    public static CategoryFragment newInstance(String username) {
        CategoryFragment fragment = new CategoryFragment();
        Bundle args = new Bundle();
        args.putString("username", username);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            username = getArguments().getString("username", "");
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentCategoryBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        updateModeButtons();

        binding.btnModeChill.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mode = "chill";
                updateModeButtons();
            }
        });

        binding.btnModeChrono.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mode = "chrono";
                updateModeButtons();
            }
        });

        binding.btnCulture.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                goToQuizz("Culture");
            }
        });

        binding.btnSciences.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                goToQuizz("Sciences");
            }
        });

        binding.btnGuyane.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                goToQuizz("Guyane");
            }
        });

        binding.btnSport.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                goToQuizz("Sport");
            }
        });

        binding.btnLeaderboard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                goToLeaderboard();
            }
        });
    }

    private void updateModeButtons() {
        if (mode.equals("chill")) {
            binding.btnModeChill.setBackground(ContextCompat.getDrawable(requireContext(), R.drawable.btn_guyane_green));
            binding.btnModeChill.setTextColor(Color.WHITE);
            binding.btnModeChrono.setBackground(ContextCompat.getDrawable(requireContext(), R.drawable.btn_answer_default));
            binding.btnModeChrono.setTextColor(Color.parseColor("#4B4B4B"));
            binding.modeHint.setText("Joue sans pression");
        } else {
            binding.btnModeChrono.setBackground(ContextCompat.getDrawable(requireContext(), R.drawable.btn_guyane_green));
            binding.btnModeChrono.setTextColor(Color.WHITE);
            binding.btnModeChill.setBackground(ContextCompat.getDrawable(requireContext(), R.drawable.btn_answer_default));
            binding.btnModeChill.setTextColor(Color.parseColor("#4B4B4B"));
            binding.modeHint.setText("Chronometre + score sauvegarde");
        }
    }

    private void goToQuizz(String category) {
        QuizzFragment quizzFragment = QuizzFragment.newInstance(username, category, mode);
        FragmentManager fragmentManager = getParentFragmentManager();
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        fragmentTransaction.replace(R.id.fragment_container_view, quizzFragment);
        fragmentTransaction.commit();
    }

    private void goToLeaderboard() {
        LeaderBoardFragment leaderboardFragment = LeaderBoardFragment.newInstance(username);
        FragmentManager fragmentManager = getParentFragmentManager();
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        fragmentTransaction.replace(R.id.fragment_container_view, leaderboardFragment);
        fragmentTransaction.commit();
    }
}