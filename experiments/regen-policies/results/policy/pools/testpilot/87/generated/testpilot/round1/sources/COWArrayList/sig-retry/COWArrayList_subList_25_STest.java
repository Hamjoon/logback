package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.List;
import java.util.ArrayList;

/**
 * Tests for {@link COWArrayList#subList(int, int)}.
 */
public class COWArrayList_subList_25_STest {

    @Test
    public void testSubList() {
        // Prepare a COWArrayList with known contents
        COWArrayList<String> original = new COWArrayList<>(new ArrayList<>());
        original.add("a");
        original.add("b");
        original.add("c");
        original.add("d");

        // Obtain a sub‑list covering indices 1 (inclusive) to 3 (exclusive)
        List<String> sub = original.subList(1, 3);

        // Verify that the sub‑list contains the expected elements and size
        assertEquals("Sub‑list size should be 2", 2, sub.size());
        assertThat(sub, Matchers.contains("b", "c"));

        // Mutate the original list after the sub‑list has been created
        original.set(1, "x");   // change element at index 1 from "b" to "x"
        original.add("e");      // append a new element

        // The sub‑list must remain a snapshot of the state at the time of creation
        // i.e., it should still contain the original "b" and "c"
        assertEquals("Sub‑list size must remain unchanged after original mutation", 2, sub.size());
        assertThat("Sub‑list must be immutable snapshot", sub, Matchers.contains("b", "c"));

        // Verify that attempts to modify the sub‑list itself throw UnsupportedOperationException
        try {
            sub.add("z");
            fail("Expected UnsupportedOperationException when adding to sub‑list");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Verify that illegal index arguments throw the correct exception
        try {
            original.subList(-1, 2);
            fail("Expected IndexOutOfBoundsException for negative fromIndex");
        } catch (IndexOutOfBoundsException expected) {
            // expected
        }

        try {
            original.subList(2, 5);
            fail("Expected IndexOutOfBoundsException for toIndex beyond size");
        } catch (IndexOutOfBoundsException expected) {
            // expected
        }

        try {
            original.subList(3, 2);
            fail("Expected IllegalArgumentException when fromIndex > toIndex");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}
