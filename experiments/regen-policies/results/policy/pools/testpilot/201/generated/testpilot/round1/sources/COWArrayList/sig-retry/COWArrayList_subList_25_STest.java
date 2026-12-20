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
        // Prepare a COWArrayList with known content.
        COWArrayList<Integer> list = new COWArrayList<>(new ArrayList<>());
        for (int i = 0; i < 5; i++) {
            list.add(i); // list = [0,1,2,3,4]
        }

        // Obtain a sub‑list covering indices 1 (inclusive) to 4 (exclusive).
        List<Integer> sub = list.subList(1, 4);
        // Verify size and content.
        assertEquals(3, sub.size());
        assertThat(sub, Matchers.contains(1, 2, 3));

        // Mutate the original list after the sub‑list has been created.
        list.add(5); // list = [0,1,2,3,4,5]

        // The sub‑list must remain a snapshot – it should not reflect the new element.
        assertEquals(3, sub.size());
        assertThat(sub, Matchers.contains(1, 2, 3));

        // The sub‑list returned by COWArrayList is expected to be unmodifiable.
        try {
            sub.add(99);
            fail("Expected UnsupportedOperationException when adding to subList");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        try {
            sub.remove(0);
            fail("Expected UnsupportedOperationException when removing from subList");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Edge case: fromIndex == toIndex should yield an empty list.
        List<Integer> empty = list.subList(2, 2);
        assertTrue(empty.isEmpty());
    }
}
