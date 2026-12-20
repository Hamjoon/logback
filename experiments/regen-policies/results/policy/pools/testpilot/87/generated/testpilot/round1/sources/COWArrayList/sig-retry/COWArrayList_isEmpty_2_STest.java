package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;

/**
 * Tests for {@link COWArrayList#isEmpty()}.
 */
public class COWArrayList_isEmpty_2_STest {

    @Test
    public void testIsEmpty() {
        // Create an empty COWArrayList using the constructor that accepts a backing list
        COWArrayList<String> list = new COWArrayList<>(new ArrayList<>());

        // Initially it should be empty
        assertTrue("New list must be empty", list.isEmpty());

        // Add an element and verify it is no longer empty
        list.add("first");
        assertFalse("List with one element must not be empty", list.isEmpty());

        // Remove the element and verify it becomes empty again
        list.remove(0);
        assertTrue("List should be empty after removing the only element", list.isEmpty());
    }
}
