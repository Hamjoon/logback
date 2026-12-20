package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

// ch.qos.logback.core.util.COWArrayList
// public boolean remove(Object o)
public class COWArrayList_remove_10_STest {

    @Test
    public void testRemove() {
        // Create and populate the list.
        // COWArrayList does not provide a no‑arg constructor, so we use the
        // constructor that accepts an initial capacity.
        COWArrayList<String> list = new COWArrayList<>(4);
        list.add("alpha");
        list.add("beta");
        list.add("gamma");
        list.add(null); // include a null element to test null handling

        // 1. Remove an existing element
        assertTrue("remove should return true for an existing element", list.remove("beta"));
        assertThat("list should no longer contain the removed element",
                list, Matchers.contains("alpha", "gamma", null));
        assertEquals("size should decrease after successful removal", 3, list.size());

        // 2. Attempt to remove a non‑existent element
        assertFalse("remove should return false when the element is not present", list.remove("delta"));
        assertEquals("size should remain unchanged after a failed removal", 3, list.size());

        // 3. Remove a null element
        assertTrue("remove should correctly handle null elements", list.remove(null));
        assertThat("list should no longer contain null",
                list, Matchers.contains("alpha", "gamma"));
        assertEquals("size should reflect removal of null", 2, list.size());

        // 4. Verify that removing the same element again returns false
        assertFalse("subsequent removal of the same element should return false", list.remove("beta"));
    }
}
