package com.example.myapplication.networking;

import android.util.Log;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class RemoteApi {

    private static final String BASE_URL = "https://api.api-ninjas.com/v1/facts";
    public static final String API_KEY = "ByWZWpHYSa0zJ/+2WaVFCg==ZXIe36StHbu1PN7S";

    public interface FactCallback {
        void onFactReceived(String fact);
    }

    public void getFact() {
        getFact(null);
    }

    public void getFact(FactCallback callback) {
        Thread thread = new Thread(new Runnable() {
            @Override
            public void run() {
                HttpURLConnection connection = null;
                try {
                    URL url = new URL(BASE_URL);
                    connection = (HttpURLConnection) url.openConnection();
                    connection.setRequestMethod("GET");
                    connection.setRequestProperty("Content-Type", "application/json");
                    connection.setRequestProperty("Accept", "application/json");
                    connection.setRequestProperty("X-Api-Key", API_KEY);
                    connection.setConnectTimeout(10000);
                    connection.setReadTimeout(10000);
                    connection.setDoInput(true);

                    // Lire la réponse
                    InputStream inputStream = connection.getInputStream();
                    BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
                    StringBuilder result = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        result.append(line);
                    }
                    reader.close();
                    inputStream.close();

                    Log.d("RemoteApi S", result.toString());

                    if (callback != null) {
                        callback.onFactReceived(result.toString());
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                } finally {
                    if (connection != null) {
                        connection.disconnect();
                    }
                }
            }
        });
        thread.start();
    }
}