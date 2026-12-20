package ch.qos.logback.core.util;

import ch.qos.logback.core.util.StringCollectionUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class StringCollectionUtil_retainMatching_2_SBDTest {

    @Test
    public void testRetainMatching() {
        // ---- Scenario 1: non‑empty pattern collection ----
        List<String> values = new ArrayList<>(Arrays.asList(
                "apple", "banana", "apricot", "blueberry"));
        List<String> patterns = Arrays.asList("a.*", ".*berry");

        // invoke the method under test
        StringCollectionUtil.retainMatching(values, patterns);

        // Expected: keep only strings that match at least one pattern
        List<String> expected = Arrays.asList("apple", "apricot", "blueberry");
        assertEquals("Values should be filtered to matching elements", expected, values);

        // ---- Scenario 2: empty pattern collection (no change) ----
        List<String> values2 = new ArrayList<>(Arrays.asList("x", "y", "z"));
        List<String> emptyPatterns = Collections.emptyList();

        // invoke the method again with empty patterns
        StringCollectionUtil.retainMatching(values2, emptyPatterns);

        // The collection must remain untouched
        List<String> expectedUnchanged = Arrays.asList("x", "y", "z");
        assertEquals("Values should remain unchanged when patterns are empty", expectedUnchanged, values2);
    }
}
