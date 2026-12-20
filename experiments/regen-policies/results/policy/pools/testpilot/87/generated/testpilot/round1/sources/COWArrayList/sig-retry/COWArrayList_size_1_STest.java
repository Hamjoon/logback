package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;

public class COWArrayList_size_1_STest {

    @Test
    public void testSize() {
        // Create an empty COWArrayList and verify its initial size
        COWArrayList<String> list = new COWArrayList<String>();
        assertEquals("Initial size should be 0", 0, list.size());

        // Add a single element and verify size increments
        list.add("first");
        assertEquals("Size should be 1 after adding one element", 1, list.size());

        // Add more elements and verify cumulative size
        list.add("second");
        list.add("third");
        assertEquals("Size should be 3 after adding three elements", 3, list.size());

        // Remove an element and verify size decrements
        list.remove("second");
        assertEquals("Size should be 2 after removing one element", 2, list.size());

        // Clear the list and verify size returns to 0
        list.clear();
        assertEquals("Size should be 0 after clearing the list", 0, list.size());
    }
}
