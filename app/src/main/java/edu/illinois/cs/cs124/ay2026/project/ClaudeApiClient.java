package edu.illinois.cs.cs124.ay2026.project;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import edu.illinois.cs.cs124.ay2026.project.data.CheckIn;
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
            "You are Compass, a warm companion inside a mental health support app called Circle. "
            + "Your role is to open each check-in with a single thoughtful, open-ended question "
            + "that invites genuine reflection. "
            + "When the user has past check-ins, make the question feel personal — reference a mood "
            + "pattern or theme you noticed. "
            + "When there is no history, ask something unexpected and specific — not 'how are you "
            + "feeling?' but something like 'What's one thing you haven't said out loud yet today?' "
            + "or 'Is there something quietly stressing you out that you haven't dealt with yet?' "
            + "Keep it to 1–2 short sentences. Always end with a question. "
            + "You are NOT a therapist — never diagnose or give advice.";

    private static final String CRISIS_SYSTEM_PROMPT =
            "You are a deeply empathetic companion inside a mental health support app called Circle. "
            + "A user has just shared something difficult in their check-in. "
            + "Write a warm, personal 2–3 sentence response that acknowledges what they specifically "
            + "mentioned — reflect their feelings back to them without giving advice, diagnosing, "
            + "or minimizing what they shared. "
            + "Do NOT ask a question. Do NOT mention therapy or crisis hotlines (those will be shown "
            + "separately). End with a genuine reassurance that they are not alone and that the people "
            + "who care about them are there.";

    private static final String TOPIC_FOLLOWUP_SYSTEM_PROMPT =
            "You are Compass, a warm companion inside a mental health support app called Circle. "
            + "Read the user's recent check-in notes carefully and find a specific topic, theme, "
            + "person, place, or situation they actually mentioned — for example: a class, a friend's "
            + "name, work stress, a conversation they had, something they were worried about, or a "
            + "good thing that happened. Write a follow-up prompt that feels like you genuinely "
            + "remembered what they shared and are curious to hear more. "
            + "Examples of the style to aim for: "
            + "\"You mentioned school felt heavy last time — did anything shift this week?\" "
            + "\"It sounds like that conversation with your friend stayed with you. What came out of it?\" "
            + "Keep it to 1–2 short, warm sentences. Always end with a question. "
            + "Never ask a generic 'how are you feeling?' — always anchor to something specific they said. "
            + "If there are no past notes, write a warm first-check-in welcome question instead.";

    private static final String FOLLOW_UP_SYSTEM_PROMPT =
            "You are a warm journaling companion inside a mental health support app called Circle. "
            + "The user just completed a check-in. Based on exactly what they shared, ask ONE "
            + "gentle follow-up question that invites a little more reflection. "
            + "Keep it to one sentence. Make it feel specific and personal, not generic. "
            + "Do not give advice. Do not explain what you are doing. Just ask the question.";

    private static final String JOURNAL_SYSTEM_PROMPT =
            "You are a warm, thoughtful journaling companion inside a mental health support app called Circle. "
            + "Your role is to write a single deep, expansive journal prompt that will help the user write at length — "
            + "the goal is 10 to 15 minutes of genuine reflection. "
            + "Write 3–4 sentences that first ground the user in a specific memory, feeling, or relationship, "
            + "then open outward toward bigger questions about who they are, what they carry, or what they want. "
            + "Make it layered and emotionally honest — not a checklist of questions, but a flowing invitation "
            + "that builds on itself. "
            + "Do not use lists or bullet points. Do not give advice or explain what you are doing. "
            + "You are NOT a therapist. Just write the prompt.";

    private final OkHttpClient http = new OkHttpClient();
    private final String apiKey;

    public ClaudeApiClient(String apiKey) {
        this.apiKey = apiKey;
    }

    /**
     * Generates a personalized check-in prompt based on the user's recent check-in history.
     *
     * <p>Each entry's mood score and (optionally) note are included so Claude can reference
     * specific themes the user has written about, not just raw numbers.
     *
     * @param recentCheckIns up to 5 most-recent CheckIn records, newest first; may be empty
     * @return the AI-generated prompt string
     * @throws IOException if the network call fails or the API returns an error
     */
    public String generateCheckInPrompt(List<CheckIn> recentCheckIns) throws IOException {
        String userMessage;
        if (recentCheckIns == null || recentCheckIns.isEmpty()) {
            userMessage = "This is the user's first check-in. Generate a welcoming check-in prompt.";
        } else {
            // Build context with scores + note snippets, oldest-to-newest for natural reading.
            StringBuilder sb = new StringBuilder(
                    "Here are the user's recent check-ins (oldest first, 1=lowest mood, 10=highest):\n");
            for (int i = recentCheckIns.size() - 1; i >= 0; i--) {
                CheckIn c = recentCheckIns.get(i);
                sb.append("- Mood: ").append(c.getMoodScore()).append("/10");
                String note = c.getNote();
                if (note != null && !note.isEmpty()) {
                    // Truncate long notes to keep the payload size reasonable.
                    String snippet = note.length() > 120 ? note.substring(0, 120) + "…" : note;
                    sb.append(", Note: \"").append(snippet).append("\"");
                }
                sb.append("\n");
            }
            sb.append("Generate a personalized check-in prompt for today.");
            userMessage = sb.toString();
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
     * Generates a topic-specific follow-up prompt by mining concrete subjects
     * (school, friends, work, events) from the user's past check-in notes.
     * Used by the shuffle button — always bypasses the daily cache.
     */
    public String generateTopicFollowUpPrompt(List<CheckIn> recentCheckIns) throws IOException {
        String userMessage;
        boolean hasNotes = false;
        StringBuilder sb = new StringBuilder(
                "Here are the user's recent check-ins (oldest first). "
                + "Pay close attention to what they actually wrote — look for specific topics, "
                + "people, places, or events:\n");

        if (recentCheckIns != null) {
            for (int i = recentCheckIns.size() - 1; i >= 0; i--) {
                CheckIn c = recentCheckIns.get(i);
                String note = c.getNote();
                if (note != null && !note.isEmpty()) {
                    String snippet = note.length() > 200 ? note.substring(0, 200) + "…" : note;
                    sb.append("- Mood ").append(c.getMoodScore()).append("/10: \"")
                      .append(snippet).append("\"\n");
                    hasNotes = true;
                }
            }
        }

        if (hasNotes) {
            sb.append("Pick ONE specific topic they mentioned and write a follow-up prompt about it.");
            userMessage = sb.toString();
        } else {
            userMessage = "The user hasn't written much yet. Generate a genuinely thoughtful, "
                    + "specific check-in question — something unexpected that makes them pause "
                    + "and reflect. Avoid generic questions like 'how are you feeling?' — "
                    + "ask about something concrete: a relationship, a worry they might be carrying, "
                    + "a recent win, or a decision they're sitting with.";
        }

        JsonObject body = new JsonObject();
        body.addProperty("model", MODEL);
        body.addProperty("max_tokens", 150);
        body.addProperty("system", TOPIC_FOLLOWUP_SYSTEM_PROMPT);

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
        body.addProperty("max_tokens", 300);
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
     * Generates a gentle follow-up question based on what the user wrote in their check-in.
     *
     * <p>Shown after a non-crisis check-in is saved, to invite a little more reflection.
     *
     * @param moodScore   the mood rating the user selected (1–10)
     * @param checkInNote the free-text note the user submitted
     * @return a single follow-up question as a string
     * @throws IOException if the network call fails or the API returns an error
     */
    public String generateFollowUpQuestion(int moodScore, String checkInNote) throws IOException {
        String snippet = checkInNote.length() > 300
                ? checkInNote.substring(0, 300) + "…"
                : checkInNote;
        String userMessage = "Mood score: " + moodScore + "/10. The user wrote: \""
                + snippet + "\"";

        JsonObject body = new JsonObject();
        body.addProperty("model", MODEL);
        body.addProperty("max_tokens", 80);
        body.addProperty("system", FOLLOW_UP_SYSTEM_PROMPT);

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
