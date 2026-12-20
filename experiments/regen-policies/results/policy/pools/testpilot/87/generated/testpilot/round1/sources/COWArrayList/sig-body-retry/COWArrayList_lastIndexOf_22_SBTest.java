package ch.qos.logback.core.util;

import java.util.ArrayList;
import org.junit.Test;
import static org.junit.Assert.*;

public class COWArrayList_lastIndexOf_22_SBTest {

    @Test
    public void testLastIndexOf() {
        // Create a fresh COWArrayList and populate it
        COWArrayList<String> list = new COWArrayList<>(new ArrayList<>());
        list.add("alpha");
        list.add("beta");
        list.add("gamma");
        list.add("alpha");   // duplicate element
        list.add(null);      // explicit null element
        list.add("beta");    // another duplicate

        // Verify lastIndexOf for a value that appears multiple times
        assertEquals("Last index of 'alpha' should be 3", 3, list.lastIndexOf("alpha"));
        assertEquals("Last index of 'beta' should be 5", 5, list.lastIndexOf("beta"));

        // Verify lastIndexOf for a value that appears only once
        assertEquals("Last index of 'gamma' should be 2", 2, list.lastIndexOf("gamma"));

        // Verify lastIndexOf for a value that does not exist
        assertEquals("Last index of non‑existent element should be -1", -1, list.lastIndexOf("delta"));

        // Verify lastIndexOf for null (null was added at index 4)
        assertEquals("Last index of null should be 4", 4, list.lastIndexOf(null));

        // Verify behavior on an empty list
        COWArrayList<String> empty = new COWArrayList<>(new ArrayList<>());
        assertEquals("Empty list should return -1 for any element", -1, empty.lastIndexOf("anything"));
        assertEquals("Empty list should return -1 for null", -1, empty.lastIndexOf(null));
    }
}
