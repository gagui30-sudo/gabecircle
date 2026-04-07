package edu.illinois.cs.cs124.ay2026.project;

import static org.junit.Assert.assertEquals;

import edu.illinois.cs.cs124.ay2026.project.data.Circle;
import org.junit.Test;

/** Unit tests that verify the {@link Circle} entity fields behave correctly. */
public class CircleTest {

    @Test
    public void circle_constructorSetsName() {
        Circle circle = new Circle("Family");
        assertEquals("Family", circle.getName());
    }

    @Test
    public void circle_defaultIdIsZero() {
        Circle circle = new Circle("Friends");
        assertEquals(0, circle.getId());
    }

    @Test
    public void circle_setAndGetId() {
        Circle circle = new Circle("Support Group");
        circle.setId(3);
        assertEquals(3, circle.getId());
    }

    @Test
    public void circle_setAndGetName() {
        Circle circle = new Circle("Old Name");
        circle.setName("New Name");
        assertEquals("New Name", circle.getName());
    }
}
