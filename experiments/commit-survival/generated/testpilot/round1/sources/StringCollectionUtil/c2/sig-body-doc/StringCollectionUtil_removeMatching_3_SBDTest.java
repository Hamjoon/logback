package ch.qos.logback.core.util;

import ch.qos.logback.core.util.StringCollectionUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class StringCollectionUtil_removeMatching_3_SBDTest {

    @Test
    public void testRemoveMatching() {
        // Prepare a collection with a mix of values
        List<String> values = new ArrayList<>(Arrays.asList(
                "apple",      // should match "^a.*"
                "banana",    // should stay
                "apricot",   // should match "^a.*"
                "cherry",    // should stay
                "blueberry"  // should match ".*berry$"
        ));

        // Patterns: any string starting with 'a' OR ending with 'berry'
        String[] patterns = {"^a.*", ".*berry$"};

        // Invoke the method under test
        StringCollectionUtil.removeMatching(values, patterns);

        // Expected remaining elements
        List<String> expected = Arrays.asList("banana", "cherry");

        // Verify that the collection now contains exactly the expected elements,
        // order is preserved because we used an ArrayList.
        assertEquals("The collection should contain only the non‑matching elements",
                expected, values);
    }
}
