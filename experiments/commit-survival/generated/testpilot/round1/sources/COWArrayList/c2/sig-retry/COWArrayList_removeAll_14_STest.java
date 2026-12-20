package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class COWArrayList_removeAll_14_STest {

    @Test
    public void testRemoveAll() {
        // Initialise list with three distinct elements
        // COWArrayList does not provide a zero‑argument constructor, so we initialise it with an empty collection
        COWArrayList<String> list = new COWArrayList<>(new ArrayList<>());

        list.add("a");
        list.add("b");
        list.add("c");

        // 1. Remove a subset of elements – should return true and leave only the non‑removed element
        Collection<String> toRemove = Arrays.asList("a", "c");
        boolean changed = list.removeAll(toRemove);
        assertTrue("removeAll should report a change when elements are removed", changed);
        assertEquals("List should contain exactly one element after removal", 1, list.size());
        assertEquals("Remaining element should be 'b'", "b", list.get(0));

        // 2. Attempt to remove an element that is not present – should return false and leave list unchanged
        boolean unchanged = list.removeAll(Collections.singleton("x"));
        assertFalse("removeAll should report no change when nothing is removed", unchanged);
        assertEquals("List size should remain unchanged", 1, list.size());

        // 3. Remove the last remaining element – list becomes empty
        boolean removedLast = list.removeAll(Collections.singleton("b"));
        assertTrue("removeAll should report a change when the last element is removed", removedLast);
        assertTrue("List should be empty after removing the last element", list.isEmpty());

        // 4. Call removeAll with an empty collection on an empty list – should return false
        boolean emptyRemoval = list.removeAll(Collections.emptyList());
        assertFalse("removeAll on an empty list with an empty collection should report no change", emptyRemoval);
        assertTrue("List should still be empty", list.isEmpty());
    }
}
