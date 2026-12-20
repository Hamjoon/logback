package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link COWArrayList#containsAll(Collection)}.
 */
public class COWArrayList_containsAll_11_STest {

    @Test
    public void testContainsAll() {
        // Prepare a COWArrayList with some elements.
        // COWArrayList does not provide a no‑arg constructor, so we initialise it with an empty collection.
        COWArrayList<String> list = new COWArrayList<>(Collections.emptyList());
        list.add("a");
        list.add("b");
        list.add("c");

        // 1. The collection is fully contained in the list → true
        List<String> subset = Arrays.asList("a", "c");
        assertTrue("List should contain all elements of subset", list.containsAll(subset));

        // 2. The collection is not fully contained (contains an element not present) → false
        List<String> notSubset = Arrays.asList("a", "d");
        assertFalse("List should not contain all elements of notSubset", list.containsAll(notSubset));

        // 3. An empty collection is always considered contained → true
        Collection<String> empty = Collections.emptyList();
        assertTrue("List should contain all elements of an empty collection", list.containsAll(empty));

        // 4. Passing null must throw NullPointerException as per Collection contract
        try {
            list.containsAll(null);
            fail("Expected NullPointerException when argument is null");
        } catch (NullPointerException expected) {
            // expected behaviour
        }
    }
}
