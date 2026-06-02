package com.example.myapplication.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface ScoreDao {

    @Insert
    void insert(CompetitiveScore score);

    @Query("SELECT * FROM scores WHERE category = :category ORDER BY score DESC, totalTimeSeconds ASC LIMIT 10")
    List<CompetitiveScore> getTopByCategory(String category);

    @Query("SELECT * FROM scores ORDER BY score DESC, totalTimeSeconds ASC LIMIT 10")
    List<CompetitiveScore> getTopAll();
}