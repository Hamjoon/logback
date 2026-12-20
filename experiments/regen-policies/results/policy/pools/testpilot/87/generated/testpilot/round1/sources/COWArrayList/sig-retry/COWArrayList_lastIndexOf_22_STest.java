package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class COWArrayList_lastIndexOf_22_STest {

    @Test
    public void testLastIndexOf() {
        // Prepare a list with duplicates and nulls
        // COWArrayList does not provide a no‑arg constructor, so we use the
        // constructor that accepts an initial capacity.
        COWArrayList<Object> list = new COWArrayList<>(10);
        list.add("a");   // index 0
        list.add("b");   // index 1
        list.add("a");   // index 2 (duplicate)
        list.add(null);  // index 3
        list.add("c");   // index 4
        list.add(null);  // index 5 (duplicate null)

        // Verify lastIndexOf for existing elements
        assertEquals("Last index of \"a\" should be 2", 2, list.lastIndexOf("a"));
        assertEquals("Last index of \"b\" should be 1", 1, list.lastIndexOf("b"));
        assertEquals("Last index of \"c\" should be 4", 4, list.lastIndexOf("c"));

        // Verify lastIndexOf for null
        assertEquals("Last index of null should be 5", 5, list.lastIndexOf(null));

        // Verify lastIndexOf for a non‑present element
        assertEquals("Last index of \"d\" (not present) should be -1", -1, list.lastIndexOf("d"));

        // Verify behavior on an empty list
        COWArrayList<Object> empty = new COWArrayList<>(0);
        assertEquals("Last index on empty list should be -1", -1, empty.lastIndexOf("any"));
        assertEquals("Last index of null on empty list should be -1", -1, empty.lastIndexOf(null));
    }
}
