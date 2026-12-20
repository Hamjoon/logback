package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collection;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link COWArrayList#retainAll(Collection)}.
 */
public class COWArrayList_retainAll_15_STest {

    @Test
    public void testRetainAll() {
        // Initialise the COWArrayList with three distinct elements.
        // COWArrayList does not provide a no‑arg constructor, so we pass an empty backing list.
        COWArrayList<String> list = new COWArrayList<>(new ArrayList<>());
        list.add("a");
        list.add("b");
        list.add("c");

        // Retain only a subset of the elements.
        Collection<String> subset = Arrays.asList("a", "c");
        boolean changed = list.retainAll(subset);

        // The operation should report a change.
        assertTrue("retainAll should return true when the list is modified", changed);
        // The list must now contain exactly the retained elements.
        assertEquals("List size after retainAll should be 2", 2, list.size());
        assertTrue("List should contain element 'a'", list.contains("a"));
        assertTrue("List should contain element 'c'", list.contains("c"));
        assertFalse("List should no longer contain element 'b'", list.contains("b"));

        // Now call retainAll with a collection that contains all current elements.
        List<String> allElements = new ArrayList<>(list);
        boolean unchanged = list.retainAll(allElements);

        // The operation should report no change.
        assertFalse("retainAll should return false when the list is not modified", unchanged);
        // The list must remain unchanged.
        assertEquals("List size should remain 2 after retainAll with all elements", 2, list.size());
        assertTrue("List should still contain element 'a'", list.contains("a"));
        assertTrue("List should still contain element 'c'", list.contains("c"));
    }
}
