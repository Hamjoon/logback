package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link COWArrayList#addAll(java.util.Collection)}.
 * The test verifies that:
 * <ul>
 *   <li>The method returns {@code true} when the supplied collection adds new elements.</li>
 *   <li>The method returns {@code false} when the supplied collection is empty.</li>
 *   <li>The underlying list is correctly updated (elements are appended in order).</li>
 * </ul>
 */
public class COWArrayList_addAll_12_SBTest {

    @Test
    public void testAddAll() {
        // Create a COWArrayList with an initial element.
        COWArrayList<String> cowList = new COWArrayList<String>();
        assertTrue("Initial add should succeed", cowList.add("a"));
        assertEquals("Size after initial add", 1, cowList.size());
        assertEquals("Content after initial add", "a", cowList.get(0));

        // 1) Adding a non‑empty collection should return true and append the elements.
        List<String> toAdd = Arrays.asList("b", "c");
        boolean result = cowList.addAll(toAdd);
        assertTrue("addAll should return true when elements are added", result);
        assertEquals("Size after addAll", 3, cowList.size());
        assertEquals("First element unchanged", "a", cowList.get(0));
        assertEquals("Second element added", "b", cowList.get(1));
        assertEquals("Third element added", "c", cowList.get(2));

        // 2) Adding an empty collection should return false and leave the list unchanged.
        boolean emptyResult = cowList.addAll(Collections.emptyList());
        assertFalse("addAll should return false when the collection is empty", emptyResult);
        assertEquals("Size should remain unchanged after adding empty collection", 3, cowList.size());
        // Verify that the existing elements are still present and in order.
        assertEquals("First element still a", "a", cowList.get(0));
        assertEquals("Second element still b", "b", cowList.get(1));
        assertEquals("Third element still c", "c", cowList.get(2));
    }
}
