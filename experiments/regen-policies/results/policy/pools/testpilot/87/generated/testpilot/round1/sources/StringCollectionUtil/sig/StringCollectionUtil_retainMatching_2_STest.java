package ch.qos.logback.core.util;

import ch.qos.logback.core.util.StringCollectionUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class StringCollectionUtil_retainMatching_2_STest {

    @Test
    public void testRetainMatching() {
        // Scenario 1: some values match the supplied regex patterns
        List<String> values = new ArrayList<>(Arrays.asList("apple", "banana", "cherry", "date"));
        List<String> patterns = Arrays.asList("^a.*", ".*e$"); // starts with 'a' OR ends with 'e'

        StringCollectionUtil.retainMatching(values, patterns);

        // Expected retained values: "apple" (starts with a) and "date" (ends with e)
        assertEquals("Only two elements should remain after retainMatching", 2, values.size());
        assertTrue("Result should contain 'apple'", values.contains("apple"));
        assertTrue("Result should contain 'date'", values.contains("date"));
        assertFalse("Result should not contain 'banana'", values.contains("banana"));
        assertFalse("Result should not contain 'cherry'", values.contains("cherry"));

        // Scenario 2: no value matches any pattern – collection should become empty
        List<String> values2 = new ArrayList<>(Arrays.asList("foo", "bar"));
        List<String> patterns2 = Collections.singletonList("baz"); // no match

        StringCollectionUtil.retainMatching(values2, patterns2);

        assertTrue("All elements should be removed when no pattern matches", values2.isEmpty());
    }
}
