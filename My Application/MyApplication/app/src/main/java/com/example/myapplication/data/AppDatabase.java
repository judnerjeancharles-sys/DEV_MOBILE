package com.example.myapplication.data;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {CompetitiveScore.class}, version = 1)
public abstract class AppDatabase extends RoomDatabase {

    public abstract ScoreDao scoreDao();

    private static AppDatabase instance;

    public static AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(
                    context.getApplicationContext(),
                    AppDatabase.class,
                    "superquiz_db"
            ).build();
        }
        return instance;
    }
}