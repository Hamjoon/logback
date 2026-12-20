package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;

public class COWArrayList_lastIndexOf_22_STest {

    @Test
    public void testLastIndexOf() {
        // Empty list should return -1 for any element
        COWArrayList<String> list = new COWArrayList<String>();
        assertEquals(-1, list.lastIndexOf("any"));

        // Populate the list with a mixture of values, including null
        list.add("a");
        list.add("b");
        list.add("a");
        list.add(null);
        list.add("c");

        // Verify lastIndexOf for existing elements
        assertEquals(2, list.lastIndexOf("a"));   // last "a" is at index 2
        assertEquals(1, list.lastIndexOf("b"));   // "b" is at index 1
        assertEquals(3, list.lastIndexOf(null));  // null is at index 3

        // Verify lastIndexOf for a non‑present element
        assertEquals(-1, list.lastIndexOf("z"));

        // Remove the last occurrence of "a" and verify the index updates
        list.remove(2);
        assertEquals(0, list.lastIndexOf("a"));   // now the only "a" is at index 0

        // Add another "b" at the end and verify that lastIndexOf reflects the new position
        list.add("b");
        assertEquals(5, list.lastIndexOf("b"));   // new "b" is at index 5
    }
}
