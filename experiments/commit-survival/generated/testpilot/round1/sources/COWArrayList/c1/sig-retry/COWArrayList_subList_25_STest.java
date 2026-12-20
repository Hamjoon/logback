package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class COWArrayList_subList_25_STest {

    @Test
    public void testSubList() {
        // Prepare a COWArrayList with known contents
        COWArrayList<Integer> list = new COWArrayList<Integer>();
        for (int i = 0; i < 10; i++) {
            list.add(i);
        }

        // Obtain a sub‑list view
        java.util.List<Integer> sub = list.subList(2, 7); // should contain 2,3,4,5,6

        // Verify size and elements
        assertEquals("subList size", 5, sub.size());
        assertThat("subList contents", sub, Matchers.contains(2, 3, 4, 5, 6));

        // The sub‑list must be a snapshot – changes to the original list must not affect it
        list.set(3, 99); // change element at index 3 (original list value 3)
        assertEquals("original list element changed", Integer.valueOf(99), list.get(3));
        // sub‑list should still see the old value (3) at its index 1
        assertEquals("subList should remain unchanged after original list mutation", Integer.valueOf(3), sub.get(1));

        // The sub‑list returned by COWArrayList is unmodifiable; attempts to modify it must fail
        try {
            sub.add(100);
            fail("Expected UnsupportedOperationException when adding to subList");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        try {
            sub.remove(0);
            fail("Expected UnsupportedOperationException when removing from subList");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        try {
            sub.set(0, 0);
            fail("Expected UnsupportedOperationException when setting an element in subList");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }
    }
}
