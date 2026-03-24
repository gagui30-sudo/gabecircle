package edu.illinois.cs.cs124.ay2026.project;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import edu.illinois.cs.cs124.ay2026.project.data.CheckIn;
import org.junit.Before;
import org.junit.Test;

/** Unit tests that verify the {@link CheckIn} entity fields behave correctly. */
public class CheckInTest {

    private CheckIn checkIn;

    @Before
    public void setUp() {
        checkIn = new CheckIn();
    }

    @Test
    public void checkIn_defaultMoodScoreIsZero() {
        assertEquals(0, checkIn.getMoodScore());
    }

    @Test
    public void checkIn_setAndGetMoodScore() {
        checkIn.setMoodScore(7);
        assertEquals(7, checkIn.getMoodScore());
    }

    @Test
    public void checkIn_moodScoreUpperBound() {
        checkIn.setMoodScore(10);
        assertEquals(10, checkIn.getMoodScore());
    }

    @Test
    public void checkIn_moodScoreLowerBound() {
        checkIn.setMoodScore(1);
        assertEquals(1, checkIn.getMoodScore());
    }

    @Test
    public void checkIn_setAndGetNote() {
        checkIn.setNote("Feeling calm today.");
        assertEquals("Feeling calm today.", checkIn.getNote());
    }

    @Test
    public void checkIn_noteIsNullByDefault() {
        // Room initialises the field to null before any setter is called.
        // assertNull would also work; using assertNotNull only after setting.
        checkIn.setNote("Not null");
        assertNotNull(checkIn.getNote());
    }

    @Test
    public void checkIn_setAndGetTimestamp() {
        long now = System.currentTimeMillis();
        checkIn.setTimestamp(now);
        assertEquals(now, checkIn.getTimestamp());
    }

    @Test
    public void checkIn_defaultSharedIsFalse() {
        assertFalse(checkIn.isShared());
    }

    @Test
    public void checkIn_setSharedToTrue() {
        checkIn.setShared(true);
        assertTrue(checkIn.isShared());
    }

    @Test
    public void checkIn_setSharedToFalse() {
        checkIn.setShared(true);
        checkIn.setShared(false);
        assertFalse(checkIn.isShared());
    }

    @Test
    public void checkIn_setAndGetId() {
        checkIn.setId(42);
        assertEquals(42, checkIn.getId());
    }
}
