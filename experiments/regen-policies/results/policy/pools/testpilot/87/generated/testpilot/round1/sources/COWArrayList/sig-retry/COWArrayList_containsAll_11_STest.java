package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class COWArrayList_containsAll_11_STest {

    @Test
    public void testContainsAll() {
        // Prepare a COWArrayList with some elements.
        // COWArrayList does not have a no‑arg constructor, so we initialise it with an empty array.
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.add("a");
        list.add("b");
        list.add("c");

        // 1. Empty collection – should always return true
        assertTrue("containsAll should return true for an empty collection",
                list.containsAll(Collections.emptyList()));

        // 2. Sub‑set collection – all elements are present
        List<String> subset = Arrays.asList("a", "c");
        assertTrue("containsAll should return true when all elements are present",
                list.containsAll(subset));

        // 3. Collection containing an element that is not in the list – should return false
        List<String> notPresent = Arrays.asList("a", "d");
        assertFalse("containsAll should return false when any element is missing",
                list.containsAll(notPresent));

        // 4. Collection with duplicate elements – duplicates do not affect the result
        List<String> duplicates = Arrays.asList("a", "a");
        assertTrue("containsAll should ignore duplicate entries in the argument collection",
                list.containsAll(duplicates));

        // 5. Null argument – must throw NullPointerException as per Collection contract
        try {
            list.containsAll(null);
            fail("Expected NullPointerException when argument collection is null");
        } catch (NullPointerException expected) {
            // Expected exception
        }
    }
}
