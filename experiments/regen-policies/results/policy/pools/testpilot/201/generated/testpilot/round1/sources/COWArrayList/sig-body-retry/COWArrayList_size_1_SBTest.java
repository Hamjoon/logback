package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class COWArrayList_size_1_SBTest {

    @Test
    public void testSize() {
        // Create an empty COWArrayList and verify its size is 0.
        // COWArrayList does not provide a no‑arg constructor, so we
        // initialise it with an empty array of the appropriate type.
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        assertEquals("Initial size should be 0", 0, list.size());

        // Add an element and verify size increments.
        list.add("first");
        assertEquals("Size should be 1 after adding one element", 1, list.size());

        // Add another element and verify size increments again.
        list.add("second");
        assertEquals("Size should be 2 after adding second element", 2, list.size());

        // Remove an element and verify size decrements.
        list.remove("first");
        assertEquals("Size should be 1 after removing one element", 1, list.size());

        // Clear the list and verify size returns to 0.
        list.clear();
        assertEquals("Size should be 0 after clearing the list", 0, list.size());
    }
}
