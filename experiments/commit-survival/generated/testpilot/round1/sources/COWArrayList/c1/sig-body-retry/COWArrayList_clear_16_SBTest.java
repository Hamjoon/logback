package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import java.util.ArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class COWArrayList_clear_16_SBTest {

    @Test
    public void testClear() {
        // Create a COWArrayList and populate it
        COWArrayList<String> list = new COWArrayList<>(new ArrayList<>());

        list.add("first");
        list.add("second");

        // Verify initial state
        assertEquals(2, list.size());
        assertFalse(list.isEmpty());
        assertThat(list, Matchers.iterableWithSize(2));
        assertEquals("first", list.get(0));
        assertEquals("second", list.get(1));

        // Clear the list
        list.clear();

        // After clear the list should be empty
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());
        assertThat(list, Matchers.emptyIterable());

        // Operations that depend on the list being empty should behave correctly
        try {
            list.get(0);
            fail("Expected IndexOutOfBoundsException after clear");
        } catch (IndexOutOfBoundsException expected) {
            // expected
        }

        // Clearing an already empty list should remain a no‑op
        list.clear();
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());

        // Adding after clear should work normally
        list.add("third");
        assertEquals(1, list.size());
        assertEquals("third", list.get(0));
        assertFalse(list.isEmpty());
    }
}
