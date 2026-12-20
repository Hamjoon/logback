package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;

public class COWArrayList_lastIndexOf_22_STest {

    @Test
    public void testLastIndexOf() {
        // Prepare a list with duplicate elements, a null element and a unique element
        // COWArrayList does not provide a no‑arg constructor, so we use the
        // constructor that accepts an initial capacity.
        COWArrayList<String> list = new COWArrayList<String>(10);
        list.add("alpha");
        list.add("beta");
        list.add("alpha");   // duplicate
        list.add(null);      // null element
        list.add("gamma");

        // Verify that the last occurrence of "alpha" is at index 2
        assertEquals("Last index of duplicate element should be the last occurrence",
                     2, list.lastIndexOf("alpha"));

        // Verify that a single‑occurrence element returns its correct index
        assertEquals("Index of 'beta' should be 1", 1, list.lastIndexOf("beta"));

        // Verify that null is handled correctly
        assertEquals("Index of null element should be 3", 3, list.lastIndexOf(null));

        // Verify that a non‑present element returns -1
        assertEquals("Non‑existent element should return -1", -1, list.lastIndexOf("delta"));

        // Clear the list and ensure lastIndexOf still returns -1 for any element
        list.clear();
        assertEquals("Empty list should return -1 for any element", -1, list.lastIndexOf("alpha"));
        assertEquals("Empty list should return -1 for null", -1, list.lastIndexOf(null));
    }
}
