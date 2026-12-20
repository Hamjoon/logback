package ch.qos.logback.core.util;

import ch.qos.logback.core.util.StringCollectionUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class StringCollectionUtil_retainMatching_2_SBTest {

    @Test
    public void testRetainMatching() {
        // ----- Scenario 1: non‑empty pattern list -----
        List<String> values = new ArrayList<>(Arrays.asList(
                "apple", "banana", "apricot", "blueberry"));
        List<String> patterns = Arrays.asList("a.*", ".*berry"); // matches strings starting with 'a' or ending with 'berry'

        // invoke the method under test
        StringCollectionUtil.retainMatching(values, patterns);

        // Expected values: "apple", "apricot", "blueberry"
        List<String> expected = Arrays.asList("apple", "apricot", "blueberry");
        assertEquals("Incorrect number of retained elements", expected.size(), values.size());
        assertTrue("Retained collection does not contain expected elements",
                values.containsAll(expected));

        // ----- Scenario 2: empty pattern list (no‑op) -----
        List<String> valuesNoChange = new ArrayList<>(Arrays.asList("cat", "dog"));
        List<String> emptyPatterns = Collections.emptyList();

        // invoke the method again with empty patterns
        StringCollectionUtil.retainMatching(valuesNoChange, emptyPatterns);

        // The collection must remain unchanged
        List<String> unchangedExpected = Arrays.asList("cat", "dog");
        assertEquals("Collection should be unchanged when patterns are empty",
                unchangedExpected, valuesNoChange);
    }
}
