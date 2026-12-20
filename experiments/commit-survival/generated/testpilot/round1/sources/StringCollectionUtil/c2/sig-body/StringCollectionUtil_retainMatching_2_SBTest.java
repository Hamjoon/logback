package ch.qos.logback.core.util;

import ch.qos.logback.core.util.StringCollectionUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class StringCollectionUtil_retainMatching_2_SBTest {

    @Test
    public void testRetainMatching() {
        // Scenario 1: non‑empty pattern list – values should be filtered to matching entries
        List<String> values = new ArrayList<>(Arrays.asList(
                "apple", "banana", "apricot", "blueberry", "cherry"));
        Collection<String> patterns = Arrays.asList("a.*", ".*berry");

        // invoke the method under test
        StringCollectionUtil.retainMatching(values, patterns);

        // Expected: "apple", "apricot" (match a.*) and "blueberry" (match .*berry)
        List<String> expected = Arrays.asList("apple", "apricot", "blueberry");
        assertEquals("Filtered collection size mismatch", expected.size(), values.size());
        assertTrue("Filtered collection does not contain expected elements",
                values.containsAll(expected));

        // Scenario 2: empty pattern list – values should remain unchanged
        List<String> original = new ArrayList<>(Arrays.asList(
                "dog", "cat", "mouse"));
        Collection<String> emptyPatterns = Collections.emptyList();

        // invoke with empty patterns
        StringCollectionUtil.retainMatching(original, emptyPatterns);

        // Expect no modification
        List<String> unchanged = Arrays.asList("dog", "cat", "mouse");
        assertEquals("Collection should be unchanged when patterns are empty",
                unchanged, original);
    }
}
