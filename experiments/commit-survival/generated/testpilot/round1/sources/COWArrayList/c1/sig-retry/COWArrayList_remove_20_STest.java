// Use this package and copy the imports your test needs.
package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link COWArrayList#remove(int)}.
 */
public class COWArrayList_remove_20_STest {

    @Test
    public void testRemove() {
        // Prepare a list with three elements.
        // Use an explicit generic type argument and an int constructor
        // to avoid the diamond‑operator inference problem.
        COWArrayList<String> list = new COWArrayList<String>(0);
        list.add("a");
        list.add("b");
        list.add("c");

        // Remove the element at index 1 (the middle element).
        String removed = list.remove(1);
        assertEquals("b", removed);
        assertEquals(2, list.size());
        assertEquals("a", list.get(0));
        assertEquals("c", list.get(1));

        // Remove the first element.
        removed = list.remove(0);
        assertEquals("a", removed);
        assertEquals(1, list.size());
        assertEquals("c", list.get(0));

        // Remove the last remaining element.
        removed = list.remove(0);
        assertEquals("c", removed);
        assertEquals(0, list.size());

        // Verify that removing from an empty list throws IndexOutOfBoundsException.
        try {
            list.remove(0);
            fail("Expected IndexOutOfBoundsException when removing from an empty list");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }

        // Add a single element again to test boundary checks.
        list.add("x");

        // Negative index should also throw IndexOutOfBoundsException.
        try {
            list.remove(-1);
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }

        // Index equal to size should throw IndexOutOfBoundsException.
        try {
            list.remove(1);
            fail("Expected IndexOutOfBoundsException for index equal to size");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }
    }
}
