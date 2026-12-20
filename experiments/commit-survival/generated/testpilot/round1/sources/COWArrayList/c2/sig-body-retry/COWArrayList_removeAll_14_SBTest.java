package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;

public class COWArrayList_removeAll_14_SBTest {

    @Test
    public void testRemoveAll() {
        // Prepare a COWArrayList with some elements.
        // COWArrayList does not have a no‑arg constructor, so we initialise it with an empty backing list.
        COWArrayList<String> list = new COWArrayList<>(new ArrayList<>());

        list.add("a");
        list.add("b");
        list.add("c");

        // Remove a mix of present and absent elements.
        Collection<String> toRemove = Arrays.asList("b", "d");
        boolean changed = list.removeAll(toRemove);

        // The method should report that the list changed.
        assertTrue("removeAll should return true when elements are removed", changed);
        // The resulting list should contain only the elements that were not removed.
        assertEquals("List should contain only the non‑removed elements",
                Arrays.asList("a", "c"), list);

        // Attempt to remove with an empty collection – no change expected.
        boolean unchanged = list.removeAll(Collections.emptyList());
        assertFalse("removeAll should return false when nothing is removed", unchanged);
        // The list should remain unchanged.
        assertEquals("List should stay the same after removing an empty collection",
                Arrays.asList("a", "c"), list);
    }
}
