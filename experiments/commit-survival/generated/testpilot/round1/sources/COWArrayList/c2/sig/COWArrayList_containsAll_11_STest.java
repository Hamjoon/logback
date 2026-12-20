package ch.qos.logback.core.util;

import ch.qos.logback.core.util.COWArrayList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class COWArrayList_containsAll_11_STest {

    @Test
    public void testContainsAll() {
        // Prepare a COWArrayList with some elements
        COWArrayList<String> list = new COWArrayList<>();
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
