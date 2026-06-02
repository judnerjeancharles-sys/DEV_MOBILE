package com.example.myapplication.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "scores")
public class CompetitiveScore {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String username;
    public String category;
    public int score;
    public int totalQuestions;
    public int totalTimeSeconds;
    public long date;

    public CompetitiveScore(String username, String category, int score,
                            int totalQuestions, int totalTimeSeconds, long date) {
        this.username = username;
        this.category = category;
        this.score = score;
        this.totalQuestions = totalQuestions;
        this.totalTimeSeconds = totalTimeSeconds;
        this.date = date;
    }
}