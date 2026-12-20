package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

// ch.qos.logback.core.util.COWArrayList
// public void clear()
public class COWArrayList_clear_16_STest {

    @Test
    public void testClear() {
        // Create a COWArrayList and populate it.
        // COWArrayList does not have a zero‑arg constructor, so we pass an empty array.
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.add("alpha");
        list.add("beta");
        list.add("gamma");

        // Verify initial state
        assertEquals(3, list.size());
        assertFalse(list.isEmpty());
        assertThat(list, Matchers.contains("alpha", "beta", "gamma"));

        // Clear the list
        list.clear();

        // Verify that the list is empty after clear
        assertEquals(0, list.size());
        assertTrue(list.isEmpty());

        // Accessing any index should throw IndexOutOfBoundsException
        try {
            list.get(0);
            fail("Expected IndexOutOfBoundsException after clear");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }

        // Iterator should have no elements
        assertFalse(list.iterator().hasNext());

        // Adding new elements after clear should work normally
        list.add("delta");
        assertEquals(1, list.size());
        assertEquals("delta", list.get(0));
    }
}
