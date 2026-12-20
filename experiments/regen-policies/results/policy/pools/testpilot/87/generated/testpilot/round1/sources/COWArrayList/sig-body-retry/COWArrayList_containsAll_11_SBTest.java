package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class COWArrayList_containsAll_11_SBTest {

    @Test
    public void testContainsAll() {
        // Prepare a COWArrayList with some elements.
        // COWArrayList does not provide a no‑arg constructor, so we initialise it
        // with an empty backing list.
        COWArrayList<String> list = new COWArrayList<>(new ArrayList<>());

        list.add("a");
        list.add("b");
        list.add("c");

        // 1. A collection that is fully contained should return true
        Collection<String> subset = Arrays.asList("a", "b");
        assertTrue("List should contain all elements of the subset", list.containsAll(subset));

        // 2. A collection that has at least one element not present should return false
        Collection<String> nonSubset = Arrays.asList("a", "d");
        assertFalse("List should not contain all elements of the non‑subset", list.containsAll(nonSubset));

        // 3. An empty collection is always considered contained
        Collection<String> empty = Collections.emptyList();
        assertTrue("List should contain all elements of an empty collection", list.containsAll(empty));

        // 4. Passing null should result in a NullPointerException (delegated to underlying list)
        try {
            list.containsAll(null);
            fail("Expected NullPointerException when passing null to containsAll");
        } catch (NullPointerException expected) {
            // Expected exception – test passes
        }
    }
}
