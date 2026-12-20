package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collection;
import java.util.Arrays;
import java.util.Collections;
import java.util.ArrayList;

public class COWArrayList_retainAll_15_STest {

    @Test
    public void testRetainAll() {
        // Setup a COWArrayList with three distinct elements.
        // COWArrayList does not provide a no‑arg constructor, so we initialise it
        // with an empty collection.
        COWArrayList<String> list = new COWArrayList<>(new ArrayList<>());

        list.add("a");
        list.add("b");
        list.add("c");

        // 1. Retain a subset of the original elements.
        Collection<String> subset = Arrays.asList("b", "c", "d"); // "d" is not present in the list
        boolean changed = list.retainAll(subset);
        assertTrue("retainAll should report a change when elements are removed", changed);
        assertEquals("List should contain only the retained elements", 2, list.size());
        assertFalse("Element 'a' should have been removed", list.contains("a"));
        assertTrue("Elements 'b' and 'c' should remain", list.containsAll(Arrays.asList("b", "c")));

        // 2. Retain all current elements – no change expected.
        Collection<String> allCurrent = Arrays.asList("b", "c");
        boolean unchanged = list.retainAll(allCurrent);
        assertFalse("retainAll should report no change when all elements are retained", unchanged);
        assertEquals("List size should stay the same when nothing is removed", 2, list.size());

        // 3. Retain an empty collection – list should become empty.
        Collection<String> empty = Collections.emptyList();
        boolean becameEmpty = list.retainAll(empty);
        assertTrue("retainAll should report a change when the list becomes empty", becameEmpty);
        assertTrue("List should be empty after retaining an empty collection", list.isEmpty());
    }
}
