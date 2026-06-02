package com.example.myapplication.ui.leaderboard;

import android.graphics.Color;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.example.myapplication.R;
import com.example.myapplication.data.AppDatabase;
import com.example.myapplication.data.CompetitiveScore;
import com.example.myapplication.databinding.FragmentLeaderboardBinding;
import com.example.myapplication.ui.category.CategoryFragment;
import com.google.android.material.tabs.TabLayout;

import java.util.List;

public class LeaderBoardFragment extends Fragment {

    private FragmentLeaderboardBinding binding;
    private String username;
    private String currentCategory = "Guyane";

    public LeaderBoardFragment() {
    }

    public static LeaderBoardFragment newInstance(String username) {
        LeaderBoardFragment fragment = new LeaderBoardFragment();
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
        binding = FragmentLeaderboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.tabLayout.addTab(binding.tabLayout.newTab().setText("Guyane"));
        binding.tabLayout.addTab(binding.tabLayout.newTab().setText("Culture"));
        binding.tabLayout.addTab(binding.tabLayout.newTab().setText("Sciences"));
        binding.tabLayout.addTab(binding.tabLayout.newTab().setText("Sport"));

        binding.tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                currentCategory = tab.getText().toString();
                loadScores();
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) { }

            @Override
            public void onTabReselected(TabLayout.Tab tab) { }
        });

        binding.backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                CategoryFragment categoryFragment = CategoryFragment.newInstance(username);
                FragmentManager fragmentManager = getParentFragmentManager();
                FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
                fragmentTransaction.replace(R.id.fragment_container_view, categoryFragment).commit();
            }
        });

        loadScores();
    }

    private void loadScores() {
        binding.scoresList.removeAllViews();
        if (getActivity() == null) return;
        final String cat = currentCategory;

        new Thread(new Runnable() {
            @Override
            public void run() {
                AppDatabase db = AppDatabase.getInstance(getActivity().getApplicationContext());
                final List<CompetitiveScore> scores = db.scoreDao().getTopByCategory(cat);

                if (getActivity() == null) return;
                getActivity().runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        displayScores(scores);
                    }
                });
            }
        }).start();
    }

    private void displayScores(List<CompetitiveScore> scores) {
        if (scores == null || scores.isEmpty()) {
            TextView empty = new TextView(getContext());
            empty.setText("Aucun score pour cette categorie.\nLance une partie en mode CHRONO !");
            empty.setTextSize(16);
            empty.setTextColor(Color.parseColor("#777777"));
            empty.setPadding(0, 32, 0, 0);
            empty.setGravity(android.view.Gravity.CENTER);
            binding.scoresList.addView(empty);
            return;
        }

        int rank = 1;
        for (CompetitiveScore s : scores) {
            LinearLayout row = new LinearLayout(getContext());
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setPadding(16, 16, 16, 16);
            int rowColor;
            if (rank == 1) rowColor = Color.parseColor("#FFF8DC");
            else if (rank == 2) rowColor = Color.parseColor("#F0F0F0");
            else if (rank == 3) rowColor = Color.parseColor("#FFE4C4");
            else rowColor = Color.WHITE;
            row.setBackgroundColor(rowColor);

            TextView rankText = new TextView(getContext());
            rankText.setText("#" + rank);
            rankText.setTextSize(18);
            rankText.setTypeface(null, android.graphics.Typeface.BOLD);
            rankText.setTextColor(Color.parseColor("#00873B"));
            LinearLayout.LayoutParams rankParams = new LinearLayout.LayoutParams(80, LinearLayout.LayoutParams.WRAP_CONTENT);
            row.addView(rankText, rankParams);

            TextView nameText = new TextView(getContext());
            nameText.setText(s.username);
            nameText.setTextSize(16);
            nameText.setTextColor(Color.parseColor("#4B4B4B"));
            LinearLayout.LayoutParams nameParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            row.addView(nameText, nameParams);

            TextView scoreText = new TextView(getContext());
            scoreText.setText(s.score + "/" + s.totalQuestions + " - " + s.totalTimeSeconds + "s");
            scoreText.setTextSize(14);
            scoreText.setTextColor(Color.parseColor("#4B4B4B"));
            row.addView(scoreText);

            binding.scoresList.addView(row);

            View spacer = new View(getContext());
            spacer.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 6));
            binding.scoresList.addView(spacer);

            rank++;
        }
    }
}