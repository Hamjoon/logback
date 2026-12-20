package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.*;

public class COWArrayList_containsAll_11_SBTest {

    @Test
    public void testContainsAll() {
        // Prepare a COWArrayList with some elements
        // COWArrayList does not have a zero‑argument constructor, so we initialise it with an empty backing list
        COWArrayList<String> list = new COWArrayList<>(new ArrayList<>());

        list.add("alpha");
        list.add("beta");
        list.add("gamma");

        // 1. containsAll should return true for a collection that is a subset of the list
        Collection<String> subset = Arrays.asList("alpha", "gamma");
        assertTrue("List should contain all elements of the subset", list.containsAll(subset));

        // 2. containsAll should return false when the collection has an element not present in the list
        Collection<String> notContained = Arrays.asList("alpha", "delta");
        assertFalse("List should not contain all elements when one is missing", list.containsAll(notContained));

        // 3. An empty collection is always considered contained
        Collection<String> empty = Collections.emptyList();
        assertTrue("List should contain all elements of an empty collection", list.containsAll(empty));

        // 4. Passing null should result in a NullPointerException (delegated to underlying list)
        try {
            list.containsAll(null);
            fail("Expected NullPointerException when passing null collection");
        } catch (NullPointerException expected) {
            // expected behaviour
        }

        // 5. A collection that is exactly the same as the list should return true
        Collection<String> exact = Arrays.asList("alpha", "beta", "gamma");
        assertTrue("List should contain all elements when collections are equal", list.containsAll(exact));
    }
}
