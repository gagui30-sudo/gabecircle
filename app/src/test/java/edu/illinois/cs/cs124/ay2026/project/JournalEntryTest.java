package edu.illinois.cs.cs124.ay2026.project;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import edu.illinois.cs.cs124.ay2026.project.data.JournalEntry;
import org.junit.Before;
import org.junit.Test;

/** Unit tests that verify the {@link JournalEntry} entity fields behave correctly. */
public class JournalEntryTest {

    private JournalEntry entry;

    @Before
    public void setUp() {
        entry = new JournalEntry();
    }

    @Test
    public void entry_defaultIdIsZero() {
        assertEquals(0, entry.getId());
    }

    @Test
    public void entry_setAndGetId() {
        entry.setId(5);
        assertEquals(5, entry.getId());
    }

    @Test
    public void entry_defaultContentIsNull() {
        assertNull(entry.getContent());
    }

    @Test
    public void entry_setAndGetContent() {
        entry.setContent("Today was a good day.");
        assertEquals("Today was a good day.", entry.getContent());
    }

    @Test
    public void entry_defaultMoodTagIsNull() {
        assertNull(entry.getMoodTag());
    }

    @Test
    public void entry_setAndGetMoodTag() {
        entry.setMoodTag("Grateful");
        assertEquals("Grateful", entry.getMoodTag());
    }

    @Test
    public void entry_defaultTimestampIsZero() {
        assertEquals(0L, entry.getTimestamp());
    }

    @Test
    public void entry_setAndGetTimestamp() {
        long now = System.currentTimeMillis();
        entry.setTimestamp(now);
        assertEquals(now, entry.getTimestamp());
    }

    @Test
    public void entry_defaultPromptIsNull() {
        assertNull(entry.getPrompt());
    }

    @Test
    public void entry_setAndGetPrompt() {
        entry.setPrompt("What made you smile today?");
        assertEquals("What made you smile today?", entry.getPrompt());
    }

    @Test
    public void entry_promptNullForFreeWrite() {
        // Free-write entries have no associated prompt.
        entry.setPrompt(null);
        assertNull(entry.getPrompt());
    }
}
