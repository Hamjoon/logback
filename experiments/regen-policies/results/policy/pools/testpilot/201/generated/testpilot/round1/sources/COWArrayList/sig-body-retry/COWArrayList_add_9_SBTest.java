package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class COWArrayList_add_9_SBTest {

    @Test
    public void testAdd() {
        // Create an empty COWArrayList using the constructor that accepts an array.
        // An empty array of the correct generic type is required because COWArrayList
        // does not provide a no‑arg constructor.
        COWArrayList<String> list = new COWArrayList<>(new String[0]);

        // Verify the list is initially empty
        assertTrue("List should be empty before adding", list.isEmpty());

        // Add an element and capture the return value
        boolean added = list.add("test-element");

        // The add method should return true according to List contract
        assertTrue("add(E) should return true when the element is added", added);

        // After adding, the list size must be 1
        assertEquals("List size should be 1 after adding one element", 1, list.size());

        // The element we added must be present at index 0
        assertEquals("The element at index 0 should be the one we added",
                     "test-element", list.get(0));

        // The list should no longer be empty
        assertFalse("List should not be empty after adding an element", list.isEmpty());
    }
}
