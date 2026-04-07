package edu.illinois.cs.cs124.ay2026.project;

import java.util.Locale;

/**
 * Classifies a journal entry's emotional tone based on keyword lists.
 *
 * <p>The word lists are injected via the constructor so this class has no Android
 * dependencies and can be tested with plain JUnit.
 */
public class SentimentAnalyzer {

    public enum Sentiment {
        POSITIVE, CONCERNING, NEUTRAL
    }

    private final String[] concerningWords;
    private final String[] positiveWords;

    public SentimentAnalyzer(String[] concerningWords, String[] positiveWords) {
        this.concerningWords = concerningWords;
        this.positiveWords = positiveWords;
    }

    /**
     * Scans {@code content} for emotionally significant words.
     *
     * <p>CONCERNING is checked first because false negatives here are more costly than
     * false positives. POSITIVE requires at least two matches to reduce false positives
     * on everyday language.
     */
    public Sentiment analyze(String content) {
        String lower = content.toLowerCase(Locale.getDefault());

        for (String word : concerningWords) {
            if (lower.contains(word)) {
                return Sentiment.CONCERNING;
            }
        }

        int positiveCount = 0;
        for (String word : positiveWords) {
            if (lower.contains(word)) {
                positiveCount++;
            }
        }
        return positiveCount >= 2 ? Sentiment.POSITIVE : Sentiment.NEUTRAL;
    }
}
