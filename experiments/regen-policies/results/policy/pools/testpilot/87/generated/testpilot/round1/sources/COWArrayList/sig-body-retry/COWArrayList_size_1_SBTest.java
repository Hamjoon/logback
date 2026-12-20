package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class COWArrayList_size_1_SBTest {

    @Test
    public void testSize() {
        // The COWArrayList implementation in Logback does not provide a zero‑argument
        // constructor.  Use the constructor that accepts an initial array (an empty
        // array is sufficient for an empty list).
        COWArrayList<String> list = new COWArrayList<>(new String[0]);

        // Verify the initial size is 0
        assertEquals("Initial size should be 0", 0, list.size());

        // Add elements and verify the size increments
        list.add("first");
        list.add("second");
        assertEquals("Size after adding two elements should be 2", 2, list.size());

        // Remove an element and verify the size decrements
        list.remove("first");
        assertEquals("Size after removing one element should be 1", 1, list.size());

        // Clear the list and verify the size returns to 0
        list.clear();
        assertEquals("Size after clear should be 0", 0, list.size());
    }
}
