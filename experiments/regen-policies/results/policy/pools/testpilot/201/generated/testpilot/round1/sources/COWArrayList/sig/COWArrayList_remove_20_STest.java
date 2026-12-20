package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link COWArrayList#remove(int)}.
 */
public class COWArrayList_remove_20_STest {

    @Test
    public void testRemove() {
        // Prepare a list with three elements
        COWArrayList<String> list = new COWArrayList<>();
        list.add("first");
        list.add("second");
        list.add("third");

        // Verify initial state
        assertEquals(3, list.size());
        assertThat(list, Matchers.contains("first", "second", "third"));

        // Remove the element at index 1 ("second")
        String removed = list.remove(1);

        // The returned element must be the one that was at that position
        assertEquals("second", removed);

        // The list size must have decreased by one
        assertEquals(2, list.size());

        // The remaining elements must be "first" and "third" in that order
        assertThat(list, Matchers.contains("first", "third"));

        // Attempt to remove with an invalid index and verify that
        // IndexOutOfBoundsException is thrown
        try {
            list.remove(5);
            fail("Expected IndexOutOfBoundsException for index 5");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }

        try {
            list.remove(-1);
            fail("Expected IndexOutOfBoundsException for index -1");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }
    }
}
