package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class COWArrayList_size_1_STest {

    @Test
    public void testSize() {
        // Create an empty COWArrayList and verify its initial size is zero.
        // COWArrayList does not provide a no‑arg constructor, so we initialise it
        // with an empty backing array.
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        assertEquals("Initial size should be 0", 0, list.size());

        // Add a single element and verify size increments to 1
        list.add("first");
        assertEquals("Size after adding one element should be 1", 1, list.size());

        // Add another element and verify size increments to 2
        list.add("second");
        assertEquals("Size after adding second element should be 2", 2, list.size());

        // Remove an element and verify size decrements accordingly
        list.remove("first");
        assertEquals("Size after removing one element should be 1", 1, list.size());

        // Clear the list and verify size returns to 0
        list.clear();
        assertEquals("Size after clearing the list should be 0", 0, list.size());
    }
}
