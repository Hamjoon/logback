package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import static org.junit.Assert.*;

public class COWArrayList_addAll_13_SBTest {

    @Test
    public void testAddAll() {
        // Prepare a COWArrayList with initial elements
        COWArrayList<String> list = new COWArrayList<>();
        list.add("a");
        list.add("b");

        // Add a non‑empty collection at index 1
        List<String> toAdd = Arrays.asList("x", "y");
        boolean result = list.addAll(1, toAdd);

        // Verify that the operation reports success and the list reflects the insertion order
        assertTrue("addAll should return true when collection is non‑empty", result);
        assertEquals("List size should be increased by the size of the added collection", 4, list.size());
        assertEquals("a", list.get(0));
        assertEquals("x", list.get(1));
        assertEquals("y", list.get(2));
        assertEquals("b", list.get(3));

        // Add an empty collection and verify that the method returns false and the list stays unchanged
        List<String> empty = Collections.emptyList();
        boolean emptyResult = list.addAll(2, empty);
        assertFalse("addAll should return false when collection is empty", emptyResult);
        assertEquals("List size should remain unchanged after adding an empty collection", 4, list.size());
        // Ensure the existing order is still intact
        assertEquals("a", list.get(0));
        assertEquals("x", list.get(1));
        assertEquals("y", list.get(2));
        assertEquals("b", list.get(3));
    }
}
