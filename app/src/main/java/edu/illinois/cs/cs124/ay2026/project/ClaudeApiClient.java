package edu.illinois.cs.cs124.ay2026.project;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.util.List;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

/**
 * Sends requests to the Claude API and returns text responses.
 *
 * <p>All methods are blocking — call them from a background thread, never from the main thread.
 */
public class ClaudeApiClient {

    private static final String API_URL = "https://api.anthropic.com/v1/messages";
    private static final String MODEL = "claude-haiku-4-5-20251001";
    private static final MediaType JSON = MediaType.get("application/json");

    /**
     * System prompt that defines Claude's role inside this app.
     *
     * <p>It tells Claude to act as a warm, non-clinical companion — not a therapist — and to keep
     * its check-in prompts short, personal, and open-ended.
     */
    private static final String SYSTEM_PROMPT =
            "You are a warm, empathetic companion inside a mental health support app called Circle. "
            + "Your role is to help users reflect on how they're feeling through gentle, open-ended "
            + "check-in questions. You are NOT a therapist and should never diagnose or give medical "
            + "advice. Keep your check-in prompt to 1–2 short sentences. Make it feel personal based "
            + "on the user's recent mood history when provided. Always end with a question.";

    private final OkHttpClient http = new OkHttpClient();
    private final String apiKey;

    public ClaudeApiClient(String apiKey) {
        this.apiKey = apiKey;
    }

    /**
     * Generates a personalized check-in prompt based on the user's recent mood scores.
     *
     * @param recentScores list of recent mood scores (1–10), most recent last; may be empty
     * @return the AI-generated prompt string
     * @throws IOException if the network call fails or the API returns an error
     */
    public String generateCheckInPrompt(List<Integer> recentScores) throws IOException {
        String userMessage;
        if (recentScores == null || recentScores.isEmpty()) {
            userMessage = "This is the user's first check-in. Generate a welcoming check-in prompt.";
        } else {
            userMessage = "The user's recent mood scores (1=lowest, 10=highest) are: "
                    + recentScores.toString()
                    + ". Generate a personalized check-in prompt for today.";
        }

        JsonObject body = new JsonObject();
        body.addProperty("model", MODEL);
        body.addProperty("max_tokens", 150);
        body.addProperty("system", SYSTEM_PROMPT);

        JsonArray messages = new JsonArray();
        JsonObject userMsg = new JsonObject();
        userMsg.addProperty("role", "user");
        userMsg.addProperty("content", userMessage);
        messages.add(userMsg);
        body.add("messages", messages);

        Request request = new Request.Builder()
                .url(API_URL)
                .header("x-api-key", apiKey)
                .header("anthropic-version", "2023-06-01")
                .header("content-type", "application/json")
                .post(RequestBody.create(body.toString(), JSON))
                .build();

        try (Response response = http.newCall(request).execute()) {
            if (!response.isSuccessful() || response.body() == null) {
                throw new IOException("Claude API error: " + response.code());
            }
            String responseBody = response.body().string();
            JsonObject json = JsonParser.parseString(responseBody).getAsJsonObject();
            return json.getAsJsonArray("content")
                    .get(0).getAsJsonObject()
                    .get("text").getAsString()
                    .trim();
        }
    }
}
