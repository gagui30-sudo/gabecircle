package edu.illinois.cs.cs124.ay2026.project;

import static org.junit.Assert.assertEquals;

import org.junit.Before;
import org.junit.Test;

/**
 * Unit tests for {@link SentimentAnalyzer}.
 *
 * <p>The word lists below mirror arrays.xml. If you add/remove words there,
 * update these arrays too so the tests stay accurate.
 */
public class SentimentAnalyzerTest {

    // --- Word lists mirrored from res/values/arrays.xml ---

    private static final String[] CONCERNING_WORDS = {
        "hopeless", "worthless", "overwhelmed", "helpless", "miserable",
        "desperate", "despair", "suicidal", "self-harm", "giving up",
        "can't go on", "not worth it", "hate myself", "want to disappear",
        "falling apart", "can't cope", "breaking down", "no reason to",
        "end it all", "nobody cares"
    };

    private static final String[] POSITIVE_WORDS = {
        "grateful", "thankful", "hopeful", "peaceful", "content",
        "energized", "motivated", "accomplished", "loved", "connected",
        "healing", "improving", "joyful", "wonderful", "excited",
        "thriving", "inspired", "refreshed", "resilient", "blessed",
        "proud", "happy", "calm"
    };

    private SentimentAnalyzer analyzer;

    @Before
    public void setUp() {
        analyzer = new SentimentAnalyzer(CONCERNING_WORDS, POSITIVE_WORDS);
    }

    // -------------------------------------------------------------------------
    // NEUTRAL cases
    // -------------------------------------------------------------------------

    @Test
    public void analyze_emptyString_returnsNeutral() {
        assertEquals(SentimentAnalyzer.Sentiment.NEUTRAL, analyzer.analyze(""));
    }

    @Test
    public void analyze_unrelatedText_returnsNeutral() {
        assertEquals(SentimentAnalyzer.Sentiment.NEUTRAL,
                analyzer.analyze("Had a sandwich for lunch and read a book."));
    }

    @Test
    public void analyze_onlyOnePositiveWord_returnsNeutral() {
        // One positive word is not enough — need at least two.
        assertEquals(SentimentAnalyzer.Sentiment.NEUTRAL,
                analyzer.analyze("I felt grateful today."));
    }

    // -------------------------------------------------------------------------
    // POSITIVE cases
    // -------------------------------------------------------------------------

    @Test
    public void analyze_twoPositiveWords_returnsPositive() {
        assertEquals(SentimentAnalyzer.Sentiment.POSITIVE,
                analyzer.analyze("I feel grateful and peaceful right now."));
    }

    @Test
    public void analyze_manyPositiveWords_returnsPositive() {
        assertEquals(SentimentAnalyzer.Sentiment.POSITIVE,
                analyzer.analyze("I am happy, calm, and grateful today."));
    }

    @Test
    public void analyze_positiveWordsCaseInsensitive_returnsPositive() {
        // analyzeEntry lowercases input, so ALL-CAPS words still match.
        assertEquals(SentimentAnalyzer.Sentiment.POSITIVE,
                analyzer.analyze("I feel GRATEFUL and PEACEFUL."));
    }

    // -------------------------------------------------------------------------
    // CONCERNING cases
    // -------------------------------------------------------------------------

    @Test
    public void analyze_singleConcerningWord_returnsConcerning() {
        assertEquals(SentimentAnalyzer.Sentiment.CONCERNING,
                analyzer.analyze("I feel hopeless about everything."));
    }

    @Test
    public void analyze_concerningWordCaseInsensitive_returnsConcerning() {
        assertEquals(SentimentAnalyzer.Sentiment.CONCERNING,
                analyzer.analyze("Feeling WORTHLESS today."));
    }

    @Test
    public void analyze_concerningPhrase_returnsConcerning() {
        assertEquals(SentimentAnalyzer.Sentiment.CONCERNING,
                analyzer.analyze("I have been giving up on my goals lately."));
    }

    @Test
    public void analyze_concerningOverridesPositive_returnsConcerning() {
        // Even two positive words must not override a concerning word.
        // This is the most important priority rule in the analyzer.
        assertEquals(SentimentAnalyzer.Sentiment.CONCERNING,
                analyzer.analyze("I'm grateful and happy but also feel hopeless."));
    }
}
