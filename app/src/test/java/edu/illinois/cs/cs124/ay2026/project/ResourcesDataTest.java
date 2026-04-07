package edu.illinois.cs.cs124.ay2026.project;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import edu.illinois.cs.cs124.ay2026.project.data.ResourceCategory;
import edu.illinois.cs.cs124.ay2026.project.data.ResourcesData;
import java.util.List;
import org.junit.Test;

/** Unit tests for {@link ResourcesData} — the static mental health resource catalogue. */
public class ResourcesDataTest {

    @Test
    public void getCategories_returnsSixCategories() {
        assertEquals(6, ResourcesData.getCategories().size());
    }

    @Test
    public void getById_idZero_returnsCrisisLines() {
        ResourceCategory category = ResourcesData.getById(0);
        assertNotNull(category);
        assertEquals("Crisis Lines", category.title);
    }

    @Test
    public void getById_idFive_returnsGriefAndLoss() {
        ResourceCategory category = ResourcesData.getById(5);
        assertNotNull(category);
        assertEquals("Grief & Loss", category.title);
    }

    @Test
    public void getById_invalidId_returnsNull() {
        assertNull(ResourcesData.getById(999));
    }

    @Test
    public void getById_negativeId_returnsNull() {
        assertNull(ResourcesData.getById(-1));
    }

    @Test
    public void eachCategory_hasAtLeastOneItem() {
        List<ResourceCategory> categories = ResourcesData.getCategories();
        for (ResourceCategory category : categories) {
            assertFalse(
                    "Category '" + category.title + "' should have at least one item",
                    category.items.isEmpty());
        }
    }

    @Test
    public void eachCategory_hasNonEmptyTitle() {
        for (ResourceCategory category : ResourcesData.getCategories()) {
            assertFalse(
                    "Category with id=" + category.id + " has an empty title",
                    category.title.isEmpty());
        }
    }
}
