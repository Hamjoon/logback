package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class COWArrayList_remove_10_STest {

    @Test
    public void testRemove() {
        // Create a list and populate it with a few elements, including a null.
        COWArrayList<String> list = new COWArrayList<>();
        list.add("first");
        list.add("second");
        list.add(null);

        // Verify initial state.
        assertThat(list.size(), Matchers.is(3));
        assertTrue(list.contains("first"));
        assertTrue(list.contains("second"));
        assertTrue(list.contains(null));

        // Remove an existing element and verify the result.
        assertTrue("remove should return true for an existing element", list.remove("first"));
        assertThat(list.size(), Matchers.is(2));
        assertFalse("list should no longer contain the removed element", list.contains("first"));

        // Attempt to remove a non‑existent element; should return false and leave the list unchanged.
        assertFalse("remove should return false when element is absent", list.remove("nonexistent"));
        assertThat(list.size(), Matchers.is(2));

        // Remove a null element; COWArrayList supports null values.
        assertTrue("remove should succeed for a null element", list.remove(null));
        assertThat(list.size(), Matchers.is(1));
        assertFalse("null should no longer be present", list.contains(null));

        // Clear the list and verify that removing from an empty list returns false.
        list.clear();
        assertThat(list.size(), Matchers.is(0));
        assertFalse("remove on an empty list should return false", list.remove("anything"));
    }
}
