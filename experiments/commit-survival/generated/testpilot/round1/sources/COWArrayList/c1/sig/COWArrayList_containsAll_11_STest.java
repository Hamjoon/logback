package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collection;
import java.util.Arrays;
import java.util.Collections;

public class COWArrayList_containsAll_11_STest {

    @Test
    public void testContainsAll() {
        // Prepare a COWArrayList with some elements
        COWArrayList<String> list = new COWArrayList<>();
        list.add("a");
        list.add("b");
        list.add("c");

        // 1. containsAll should return true for a subset of the list
        Collection<String> subset = Arrays.asList("a", "b");
        assertTrue("List should contain all elements of subset", list.containsAll(subset));

        // 2. containsAll should return false when at least one element is missing
        Collection<String> notSubset = Arrays.asList("a", "d");
        assertFalse("List should not contain all elements of notSubset", list.containsAll(notSubset));

        // 3. An empty collection is always considered contained
        assertTrue("List should contain all elements of an empty collection", list.containsAll(Collections.emptyList()));

        // 4. containsAll should return true when the collection equals the list
        Collection<String> equal = Arrays.asList("a", "b", "c");
        assertTrue("List should contain all elements of an equal collection", list.containsAll(equal));

        // 5. Passing null should throw NullPointerException
        try {
            list.containsAll(null);
            fail("Expected NullPointerException when passing null to containsAll");
        } catch (NullPointerException expected) {
            // Expected exception
        }
    }
}
