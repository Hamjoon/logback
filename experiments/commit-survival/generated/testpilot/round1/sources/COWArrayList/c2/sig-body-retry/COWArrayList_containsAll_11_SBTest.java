package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.*;

public class COWArrayList_containsAll_11_SBTest {

    @Test
    public void testContainsAll() {
        // Prepare a COWArrayList with some elements.
        // The COWArrayList class does not provide a no‑arg constructor, so we
        // instantiate it with an empty backing list.
        COWArrayList<String> cowList = new COWArrayList<>(new ArrayList<>());

        cowList.add("alpha");
        cowList.add("beta");
        cowList.add("gamma");

        // 1. containsAll should return true when the collection is a subset
        Collection<String> subset = Arrays.asList("alpha", "gamma");
        assertTrue("COWArrayList should contain all elements of the subset",
                cowList.containsAll(subset));

        // 2. containsAll should return false when the collection has an element not present
        Collection<String> notSubset = Arrays.asList("alpha", "delta");
        assertFalse("COWArrayList should not contain all elements of the non‑subset",
                cowList.containsAll(notSubset));

        // 3. containsAll should return true for an empty collection (vacuously true)
        Collection<String> empty = Collections.emptyList();
        assertTrue("COWArrayList should contain all elements of an empty collection",
                cowList.containsAll(empty));

        // 4. containsAll should throw NullPointerException when the argument is null
        try {
            cowList.containsAll(null);
            fail("Expected NullPointerException when argument is null");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}
