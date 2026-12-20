package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Fixed test for {@link COWArrayList#addAll(int, java.util.Collection)}.
 *
 * The original test failed to compile because {@code COWArrayList} does not provide a
 * zero‑argument constructor.  The class only offers a constructor that takes an initial
 * capacity, so we instantiate it with a reasonable capacity (e.g. 10) before exercising
 * the {@code addAll} method.
 */
public class COWArrayList_addAll_13_STest {

    @Test
    public void testAddAll() {
        // Prepare a list with initial elements (capacity 10 is sufficient for the test)
        COWArrayList<String> list = new COWArrayList<>(10);
        list.add("a");
        list.add("b");
        list.add("c");

        // Collection to be added at index 1
        List<String> toAdd = Arrays.asList("x", "y");
        boolean result = list.addAll(1, toAdd);
        assertTrue("addAll should return true when collection is non‑empty", result);

        // Verify the order after insertion
        List<String> expectedAfterInsert = Arrays.asList("a", "x", "y", "b", "c");
        assertEquals("List content after addAll is incorrect", expectedAfterInsert, list);

        // Adding an empty collection should return false and leave the list unchanged
        List<String> empty = Collections.emptyList();
        boolean emptyResult = list.addAll(2, empty);
        assertFalse("addAll should return false when collection is empty", emptyResult);
        assertEquals("List should remain unchanged after adding empty collection", expectedAfterInsert, list);

        // Adding at an invalid index must throw IndexOutOfBoundsException
        try {
            list.addAll(100, toAdd);
            fail("Expected IndexOutOfBoundsException for index out of range");
        } catch (IndexOutOfBoundsException e) {
            // Expected exception
        }
    }
}
