package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.List;

public class COWArrayList_subList_25_SBTest {

    @Test
    public void testSubList() {
        // Create a COWArrayList and populate it
        COWArrayList<Integer> list = new COWArrayList<>();
        for (int i = 1; i <= 5; i++) {
            list.add(i); // list = [1,2,3,4,5]
        }

        // Obtain a sub‑list view of elements 2..4 (indices 1 inclusive, 4 exclusive)
        List<Integer> sub = list.subList(1, 4);
        // Verify the sub‑list contains the expected elements
        assertThat(sub, Matchers.contains(2, 3, 4));

        // Mutate the original list after the sub‑list has been created
        list.add(6);          // list = [1,2,3,4,5,6]
        list.set(2, 99);      // list = [1,2,99,4,5,6]

        // The previously obtained sub‑list must remain unchanged because COWArrayList
        // creates a copy on write; the sub‑list still refers to the old underlying list.
        assertThat(sub, Matchers.contains(2, 3, 4));

        // Verify that the original list reflects the mutations
        assertThat(list, Matchers.contains(1, 2, 99, 4, 5, 6));

        // Verify that illegal arguments to subList throw the correct exception
        try {
            list.subList(-1, 2);
            fail("Expected IndexOutOfBoundsException for negative fromIndex");
        } catch (IndexOutOfBoundsException expected) {
            // expected
        }

        try {
            list.subList(2, 100);
            fail("Expected IndexOutOfBoundsException for toIndex beyond size");
        } catch (IndexOutOfBoundsException expected) {
            // expected
        }

        try {
            list.subList(4, 3);
            fail("Expected IllegalArgumentException for fromIndex > toIndex");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}
