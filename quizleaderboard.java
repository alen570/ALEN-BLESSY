import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.*;
import java.util.stream.Collectors;

public class QuizLeaderboard {
    // API Details from the assignment [cite: 19, 20, 38]
    private static final String BASE_URL = "https://devapigw.vidalhealthtpa.com/srm-quiz-task";
    private static final String REG_NO = "RA2311004050046"; 

    public static void main(String[] args) throws Exception {
        HttpClient client = HttpClient.newHttpClient();
        Gson gson = new Gson();
        
        // Map to store unique events using (roundId + participant) as the key [cite: 13, 56]
        Map<String, Integer> uniqueEvents = new HashMap<>();

        // 1. Poll the validator API 10 times [cite: 11, 68]
        for (int i = 0; i <= 9; i++) {
            System.out.println("Fetching Poll Index: " + i);
            String url = BASE_URL + "/quiz/messages?regNo=" + REG_NO + "&poll=" + i;
            
            HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).GET().build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            JsonObject jsonResponse = gson.fromJson(response.body(), JsonObject.class);
            JsonArray events = jsonResponse.getAsJsonArray("events");

            if (events != null) {
                for (var element : events) {
                    JsonObject event = element.getAsJsonObject();
                    String roundId = event.get("roundId").getAsString();
                    String participant = event.get("participant").getAsString();
                    int score = event.get("score").getAsInt();

                    // Deduplicate: only add if this specific round for this participant hasn't been seen [cite: 9, 65]
                    String key = roundId + "|" + participant;
                    uniqueEvents.putIfAbsent(key, score);
                }
            }

            // 2. Mandatory 5-second delay between each poll request 
            if (i < 9) {
                System.out.println("Waiting 5 seconds...");
                Thread.sleep(5000);
            }
        }

        // 3. Aggregate scores per participant [cite: 14]
        Map<String, Integer> scoreAggregation = new HashMap<>();
        for (String key : uniqueEvents.keySet()) {
            String participant = key.split("\\|")[1];
            scoreAggregation.put(participant, scoreAggregation.getOrDefault(participant, 0) + uniqueEvents.get(key));
        }

        // 4. Generate leaderboard sorted by totalScore [cite: 8, 15]
        List<Map<String, Object>> leaderboard = scoreAggregation.entrySet().stream()
                .sorted((a, b) -> b.getValue().compareTo(a.getValue())) // Sort descending
                .map(entry -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("participant", entry.getKey());
                    map.put("totalScore", entry.getValue());
                    return map;
                })
                .collect(Collectors.toList());

        // 5. Submit leaderboard once [cite: 17, 72]
        JsonObject submissionBody = new JsonObject();
        submissionBody.addProperty("regNo", REG_NO);
        submissionBody.add("leaderboard", gson.toJsonTree(leaderboard));

        HttpRequest postRequest = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/quiz/submit"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(gson.toJson(submissionBody)))
                .build();

        HttpResponse<String> finalResponse = client.send(postRequest, HttpResponse.BodyHandlers.ofString());
        
        System.out.println("--- SUBMISSION RESULT ---");
        System.out.println(finalResponse.body()); // Should show "isCorrect": true [cite: 50]
    }
}
