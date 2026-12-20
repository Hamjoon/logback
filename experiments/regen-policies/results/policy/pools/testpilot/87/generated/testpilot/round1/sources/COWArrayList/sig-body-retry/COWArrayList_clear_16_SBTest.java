package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class COWArrayList_clear_16_SBTest {

    @Test
    public void testClear() {
        // Create a COWArrayList and populate it.
        // The COWArrayList class does not provide a zero‑argument constructor,
        // so we initialise it with an empty array.
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.add("first");
        list.add("second");

        // Verify initial state
        assertEquals("List should contain 2 elements before clear", 2, list.size());
        assertFalse("List should not be empty before clear", list.isEmpty());

        // Clear the list
        list.clear();

        // Verify that the list is now empty
        assertEquals("List should contain 0 elements after clear", 0, list.size());
        assertTrue("List should be empty after clear", list.isEmpty());

        // Ensure that the list can be used again after clear
        list.add("third");
        assertEquals("List should contain 1 element after adding post‑clear", 1, list.size());
        assertEquals("The element added after clear should be retrievable", "third", list.get(0));

        // Clearing an already empty list should be a no‑op and not throw
        list.clear();
        assertEquals("Clearing an already empty list should keep size at 0", 0, list.size());
        assertTrue("List should remain empty after second clear", list.isEmpty());
    }
}
