package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;

public class COWArrayList_add_19_STest {

    @Test
    public void testAdd() {
        // Prepare a list with three elements
        // COWArrayList does not have a no‑arg constructor, so we initialise it with an empty array
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.add("a");
        list.add("b");
        list.add("c");

        // Capture the internal state before the mutation
        Object[] snapshotBefore = list.toArray();

        // Insert a new element at index 1
        list.add(1, "x");

        // Verify size and order after insertion
        assertEquals(4, list.size());
        assertEquals("a", list.get(0));
        assertEquals("x", list.get(1));
        assertEquals("b", list.get(2));
        assertEquals("c", list.get(3));

        // The snapshot taken before the mutation must remain unchanged
        assertArrayEquals(new Object[] { "a", "b", "c" }, snapshotBefore);

        // Adding at an illegal index should throw IndexOutOfBoundsException
        try {
            list.add(10, "y");
            fail("Expected IndexOutOfBoundsException for index 10");
        } catch (IndexOutOfBoundsException expected) {
            // expected exception
        }
    }
}
