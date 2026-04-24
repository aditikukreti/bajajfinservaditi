package com.quiz;

import okhttp3.*;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.*;

public class Main {

    
    private static final String REG_NO = "RA2311028010050";
    private static final String BASE_URL = "https://devapigw.vidalhealthtpa.com/srm-quiz-task";

    public static void main(String[] args) throws Exception {
        OkHttpClient client = new OkHttpClient();

        
        Set<String> seen = new HashSet<>();

        
        Map<String, Integer> scores = new HashMap<>();

        System.out.println("Starting 10 polls...\n");

        for (int poll = 0; poll <= 9; poll++) {
            System.out.println("Polling index: " + poll);

            String url = BASE_URL + "/quiz/messages?regNo=" + REG_NO + "&poll=" + poll;
            Request request = new Request.Builder().url(url).get().build();

            try (Response response = client.newCall(request).execute()) {
                String body = response.body().string();
                System.out.println("Response: " + body);

                JSONObject json = new JSONObject(body);
                JSONArray events = json.getJSONArray("events");

                for (int i = 0; i < events.length(); i++) {
                    JSONObject event = events.getJSONObject(i);
                    String roundId    = event.getString("roundId");
                    String participant = event.getString("participant");
                    int score         = event.getInt("score");

                    // Deduplication key
                    String key = roundId + "::" + participant;

                    if (seen.contains(key)) {
                        System.out.println("  ⚠ Duplicate skipped: " + key);
                    } else {
                        seen.add(key);
                        scores.merge(participant, score, Integer::sum);
                        System.out.println("  ✔ Added: " + participant + " +" + score);
                    }
                }
            }

            
            if (poll < 9) {
                System.out.println("Waiting 5 seconds...\n");
                Thread.sleep(5000);
            }
        }

        
        List<Map.Entry<String, Integer>> leaderboard = new ArrayList<>(scores.entrySet());
        leaderboard.sort((a, b) -> b.getValue() - a.getValue());

        System.out.println("\n=== LEADERBOARD ===");
        JSONArray leaderboardArray = new JSONArray();
        int totalScore = 0;

        for (Map.Entry<String, Integer> entry : leaderboard) {
            System.out.println(entry.getKey() + ": " + entry.getValue());
            totalScore += entry.getValue();

            JSONObject obj = new JSONObject();
            obj.put("participant", entry.getKey());
            obj.put("totalScore", entry.getValue());
            leaderboardArray.put(obj);
        }

        System.out.println("Combined Total Score: " + totalScore);

        
        JSONObject submitBody = new JSONObject();
        submitBody.put("regNo", REG_NO);
        submitBody.put("leaderboard", leaderboardArray);

        System.out.println("\nSubmitting leaderboard...");
        System.out.println("Payload: " + submitBody.toString(2));

        RequestBody reqBody = RequestBody.create(
            submitBody.toString(),
            MediaType.parse("application/json")
        );
        Request submitRequest = new Request.Builder()
            .url(BASE_URL + "/quiz/submit")
            .post(reqBody)
            .addHeader("Content-Type", "application/json")
            .build();

        try (Response submitResponse = client.newCall(submitRequest).execute()) {
            String result = submitResponse.body().string();
            System.out.println("\n=== SUBMISSION RESULT ===");
            System.out.println(result);
        }
    }
}