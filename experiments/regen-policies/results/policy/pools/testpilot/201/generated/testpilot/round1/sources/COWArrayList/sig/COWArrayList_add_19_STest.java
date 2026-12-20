package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link COWArrayList#add(int, Object)}.
 */
public class COWArrayList_add_19_STest {

    @Test
    public void testAdd() {
        // Create a fresh COWArrayList and populate it with two elements.
        COWArrayList<String> list = new COWArrayList<>();
        list.add("first");
        list.add("third");

        // Insert an element in the middle (index 1).
        list.add(1, "second");

        // Verify size and ordering after the insertion.
        assertEquals("List size should be 3 after insertion", 3, list.size());
        assertEquals("Element at index 0 should be 'first'", "first", list.get(0));
        assertEquals("Element at index 1 should be 'second'", "second", list.get(1));
        assertEquals("Element at index 2 should be 'third'", "third", list.get(2));

        // Insert at the beginning (index 0) and verify the shift.
        list.add(0, "zero");
        assertEquals("List size should be 4 after second insertion", 4, list.size());
        assertEquals("Element at index 0 should now be 'zero'", "zero", list.get(0));
        assertEquals("Element at index 1 should be previous 'first'", "first", list.get(1));

        // Insert at the end (index == size) and verify.
        list.add(list.size(), "last");
        assertEquals("List size should be 5 after appending", 5, list.size());
        assertEquals("Last element should be 'last'", "last", list.get(4));

        // Verify that an out‑of‑bounds index throws the expected exception.
        try {
            list.add(10, "out-of-bounds");
            fail("Expected IndexOutOfBoundsException for index 10");
        } catch (IndexOutOfBoundsException e) {
            // Expected path – test passes.
        }

        // Verify that a negative index also throws IndexOutOfBoundsException.
        try {
            list.add(-1, "negative");
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException e) {
            // Expected path – test passes.
        }
    }
}
