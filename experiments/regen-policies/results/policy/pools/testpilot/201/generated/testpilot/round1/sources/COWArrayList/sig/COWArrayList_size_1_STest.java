package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;

public class COWArrayList_size_1_STest {

    @Test
    public void testSize() {
        // Create an empty COWArrayList
        COWArrayList<String> list = new COWArrayList<>();

        // Verify that a newly created list reports size 0
        assertEquals("Initial size should be 0", 0, list.size());

        // Add a single element and verify size increments to 1
        list.add("first");
        assertEquals("Size after adding one element", 1, list.size());

        // Add two more elements and verify size reflects the total count
        list.add("second");
        list.add("third");
        assertEquals("Size after adding three elements", 3, list.size());

        // Remove one element and verify size decrements accordingly
        list.remove("second");
        assertEquals("Size after removing one element", 2, list.size());

        // Clear the list and verify size returns to 0
        list.clear();
        assertEquals("Size after clear", 0, list.size());
    }
}
