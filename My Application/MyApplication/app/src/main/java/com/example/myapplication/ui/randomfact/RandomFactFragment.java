package com.example.myapplication.ui.randomfact;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.example.myapplication.R;
import com.example.myapplication.databinding.FragmentRandomFactBinding;
import com.example.myapplication.networking.RemoteApi;
import com.example.myapplication.ui.category.CategoryFragment;

public class RandomFactFragment extends Fragment {

    private FragmentRandomFactBinding binding;
    private RemoteApi remoteApi;
    private String username;
    private String category;

    public RandomFactFragment() {
    }

    public static RandomFactFragment newInstance(String username, String category) {
        RandomFactFragment fragment = new RandomFactFragment();
        Bundle args = new Bundle();
        args.putString("username", username);
        args.putString("category", category);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        remoteApi = new RemoteApi();
        if (getArguments() != null) {
            username = getArguments().getString("username", "");
            category = getArguments().getString("category", "Culture");
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentRandomFactBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        showBestScore();
        loadNewFact();

        binding.newFactButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loadNewFact();
            }
        });

        binding.restartButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                goBackToCategory();
            }
        });
    }

    private void showBestScore() {
        if (getActivity() == null) {
            return;
        }
        SharedPreferences prefs = getActivity().getSharedPreferences("SuperQuizPrefs", Context.MODE_PRIVATE);
        int best = prefs.getInt("bestScore_" + category, 0);
        binding.bestScoreText.setText("Meilleur score " + category + " : " + best);
    }

    private void loadNewFact() {
        binding.factText.setText("Chargement...");
        remoteApi.getFact(new RemoteApi.FactCallback() {
            @Override
            public void onFactReceived(final String fact) {
                if (getActivity() == null) {
                    return;
                }
                getActivity().runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        String displayed = fact;
                        int start = fact.indexOf("\"fact\":\"");
                        if (start != -1) {
                            start = start + 8;
                            int end = fact.indexOf("\"", start);
                            if (end != -1) {
                                displayed = fact.substring(start, end);
                            }
                        }
                        binding.factText.setText(displayed);
                    }
                });
            }
        });
    }

    private void goBackToCategory() {
        CategoryFragment categoryFragment = CategoryFragment.newInstance(username);
        FragmentManager fragmentManager = getParentFragmentManager();
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        fragmentTransaction.replace(R.id.fragment_container_view, categoryFragment).commit();
    }
}