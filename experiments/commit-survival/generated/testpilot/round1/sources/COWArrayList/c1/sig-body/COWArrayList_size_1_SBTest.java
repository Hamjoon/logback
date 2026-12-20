package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class COWArrayList_size_1_SBTest {

    @Test
    public void testSize() {
        // Create an empty COWArrayList
        COWArrayList<String> list = new COWArrayList<>();

        // Initially the size should be 0
        assertEquals("Initial size should be 0", 0, list.size());

        // Add a single element and verify size increments
        list.add("first");
        assertEquals("Size after adding one element should be 1", 1, list.size());

        // Add another element and verify size increments again
        list.add("second");
        assertEquals("Size after adding two elements should be 2", 2, list.size());

        // Remove an element and verify size decrements
        list.remove("first");
        assertEquals("Size after removing one element should be 1", 1, list.size());

        // Clear the list and verify size returns to 0
        list.clear();
        assertEquals("Size after clearing the list should be 0", 0, list.size());
    }
}
