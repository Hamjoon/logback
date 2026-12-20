package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Fixed test for {@link COWArrayList#containsAll(java.util.Collection)}.
 *
 * The original test failed because {@code COWArrayList} does not provide a
 * zero‑argument constructor.  The class only offers a constructor that takes an
 * existing {@code List} (or another collection) to wrap.  We therefore create
 * the list with an empty {@code ArrayList} and pass it to the constructor.
 */
public class COWArrayList_containsAll_11_STest {

    @Test
    public void testContainsAll() {
        // Prepare a COWArrayList with some elements
        COWArrayList<String> list = new COWArrayList<>(new ArrayList<>());
        list.add("a");
        list.add("b");
        list.add("c");

        // 1. Empty collection should always be contained
        assertTrue("Empty collection should be contained", list.containsAll(Collections.emptyList()));

        // 2. Sub‑set collection should be contained
        List<String> subset = Arrays.asList("a", "c");
        assertTrue("Subset should be contained", list.containsAll(subset));

        // 3. Collection with a missing element should not be contained
        List<String> notContained = Arrays.asList("a", "d");
        assertFalse("Collection with missing element should not be contained", list.containsAll(notContained));

        // 4. Collection equal to the list should be contained
        List<String> equal = Arrays.asList("a", "b", "c");
        assertTrue("Exact match should be contained", list.containsAll(equal));

        // 5. Passing null should throw NullPointerException
        try {
            list.containsAll(null);
            fail("Expected NullPointerException when argument is null");
        } catch (NullPointerException expected) {
            // Expected exception
        }
    }
}
