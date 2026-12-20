package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Fixed test for {@link COWArrayList#containsAll(Collection)}.
 *
 * The original test failed to compile because {@code COWArrayList} does not provide a
 * no‑argument constructor, so the diamond operator could not infer the generic type.
 * This version uses the constructor that accepts an initial capacity (the most common
 * constructor in Logback's {@code COWArrayList}) to create the list instance.
 */
public class COWArrayList_containsAll_11_SBTest {

    @Test
    public void testContainsAll() {
        // Prepare a COWArrayList with some elements (using a constructor that exists)
        COWArrayList<String> cowList = new COWArrayList<>(10);
        cowList.add("alpha");
        cowList.add("beta");
        cowList.add("gamma");

        // 1. Positive case: collection is a subset of the list
        List<String> subset = new ArrayList<>();
        subset.add("alpha");
        subset.add("beta");
        assertTrue("COWArrayList should contain all elements of the subset",
                cowList.containsAll(subset));

        // 2. Negative case: collection contains an element not present in the list
        List<String> notSubset = new ArrayList<>();
        notSubset.add("alpha");
        notSubset.add("delta"); // not in cowList
        assertFalse("COWArrayList should not contain all elements when one is missing",
                cowList.containsAll(notSubset));

        // 3. After mutating the COWArrayList, containsAll should reflect the new state
        cowList.add("delta");
        assertTrue("After adding 'delta', the list should now contain all elements of notSubset",
                cowList.containsAll(notSubset));

        // 4. Null argument should result in NullPointerException (delegated to underlying list)
        try {
            cowList.containsAll(null);
            fail("Expected NullPointerException when passing null to containsAll");
        } catch (NullPointerException expected) {
            // expected path
        }

        // 5. Empty collection should always return true
        Collection<String> empty = new ArrayList<>();
        assertTrue("containsAll should return true for an empty collection",
                cowList.containsAll(empty));
    }
}
