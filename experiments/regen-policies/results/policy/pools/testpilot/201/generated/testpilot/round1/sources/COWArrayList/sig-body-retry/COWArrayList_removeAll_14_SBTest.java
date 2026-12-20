package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.*;

public class COWArrayList_removeAll_14_SBTest {

    @Test
    public void testRemoveAll() {
        // Prepare a COWArrayList with known elements.
        // COWArrayList does not provide a no‑arg constructor in this version,
        // so we initialise it with an empty backing list.
        COWArrayList<String> list = new COWArrayList<>(new ArrayList<>());

        list.add("a");
        list.add("b");
        list.add("c");

        // Remove a mix of present and absent elements.
        boolean changed = list.removeAll(Arrays.asList("b", "x"));
        // The method should report a change because "b" was removed.
        assertTrue("removeAll should return true when it removes at least one element", changed);
        // Verify the resulting contents.
        assertEquals("List size should be 2 after removal", 2, list.size());
        assertThat("Remaining elements should be a and c", list, Matchers.contains("a", "c"));

        // Attempt to remove elements that are not present.
        boolean unchanged = list.removeAll(Collections.singleton("y"));
        // No elements were removed, so the method should return false.
        assertFalse("removeAll should return false when no elements are removed", unchanged);
        // The list should remain unchanged.
        assertEquals("List size should stay 2 when nothing is removed", 2, list.size());
        assertThat("List contents should still be a and c", list, Matchers.contains("a", "c"));
    }
}
