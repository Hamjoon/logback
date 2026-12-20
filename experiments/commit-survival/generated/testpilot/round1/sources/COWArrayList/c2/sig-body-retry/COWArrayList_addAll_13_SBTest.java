package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class COWArrayList_addAll_13_SBTest {

    @Test
    public void testAddAll() {
        // Prepare a COWArrayList with initial elements
        COWArrayList<String> list = new COWArrayList<String>();
        list.add("a");
        list.add("b");
        list.add("c");

        // Add a non‑empty collection at index 1
        List<String> toAdd = Arrays.asList("x", "y");
        boolean changed = list.addAll(1, toAdd);

        // Verify that the method reports a change
        assertTrue("addAll should return true when collection is non‑empty", changed);
        // Verify the new size and order of elements
        assertEquals("List size after insertion", 5, list.size());
        assertEquals("a", list.get(0));
        assertEquals("x", list.get(1));
        assertEquals("y", list.get(2));
        assertEquals("b", list.get(3));
        assertEquals("c", list.get(4));

        // Add an empty collection at index 2 and verify no change
        boolean unchanged = list.addAll(2, Collections.emptyList());
        assertFalse("addAll should return false when collection is empty", unchanged);
        // The list should remain exactly as before
        assertEquals("List size should stay unchanged after adding empty collection", 5, list.size());
        assertEquals("a", list.get(0));
        assertEquals("x", list.get(1));
        assertEquals("y", list.get(2));
        assertEquals("b", list.get(3));
        assertEquals("c", list.get(4));
    }
}
