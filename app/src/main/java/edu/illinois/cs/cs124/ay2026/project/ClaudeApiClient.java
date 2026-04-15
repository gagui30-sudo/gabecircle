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

    private static final String CRISIS_SYSTEM_PROMPT =
            "You are a deeply empathetic companion inside a mental health support app called Circle. "
            + "A user has just shared something difficult in their check-in. "
            + "Write a warm, personal 2–3 sentence response that acknowledges what they specifically "
            + "mentioned — reflect their feelings back to them without giving advice, diagnosing, "
            + "or minimizing what they shared. "
            + "Do NOT ask a question. Do NOT mention therapy or crisis hotlines (those will be shown "
            + "separately). End with a genuine reassurance that they are not alone and that the people "
            + "who care about them are there.";

    private static final String JOURNAL_SYSTEM_PROMPT =
            "You are a warm, thoughtful journaling companion inside a mental health support app called Circle. "
            + "Your role is to offer a single, gentle journal prompt that helps the user slow down and reflect. "
            + "You are NOT a therapist. Keep the prompt to 1–2 sentences — make it open-ended, emotionally "
            + "safe, and specific enough to spark real reflection. Do not use lists or bullet points. "
            + "Do not explain what you are doing. Just write the prompt.";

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

    /**
     * Generates a daily journal prompt to help the user reflect.
     *
     * <p>The prompt rotates with the day-of-week seed so it feels fresh each day
     * without requiring any personal history. Falls back to a static prompt if the API is
     * unavailable.
     *
     * @param dayOfYear  used as a seed hint so prompts vary day-to-day
     * @return the AI-generated journal prompt
     * @throws IOException if the network call fails or the API returns an error
     */
    public String generateJournalPrompt(int dayOfYear) throws IOException {
        String userMessage =
                "Generate a fresh journal prompt for day " + dayOfYear + " of the year. "
                + "The topic should feel natural for quiet self-reflection.";

        JsonObject body = new JsonObject();
        body.addProperty("model", MODEL);
        body.addProperty("max_tokens", 120);
        body.addProperty("system", JOURNAL_SYSTEM_PROMPT);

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

    /**
     * Generates a warm, personalized acknowledgment of a concerning check-in entry.
     *
     * <p>The response reflects the specific feelings and themes the user expressed,
     * without giving advice or mentioning resources (those are shown separately).
     *
     * @param checkInContent the text the user wrote in their check-in
     * @return a 2–3 sentence empathetic acknowledgment
     * @throws IOException if the network call fails or the API returns an error
     */
    public String generateCrisisAcknowledgment(String checkInContent) throws IOException {
        String userMessage = "The user wrote in their check-in: \"" + checkInContent + "\"";

        JsonObject body = new JsonObject();
        body.addProperty("model", MODEL);
        body.addProperty("max_tokens", 120);
        body.addProperty("system", CRISIS_SYSTEM_PROMPT);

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
