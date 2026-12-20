package ch.qos.logback.core.util;

import ch.qos.logback.core.util.StringCollectionUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class StringCollectionUtil_retainMatching_2_SBTest {

    @Test
    public void testRetainMatching() {
        // Scenario 1: patterns match a subset of values
        List<String> values = new ArrayList<>(Arrays.asList("apple", "banana", "apricot", "blueberry"));
        List<String> patterns = Arrays.asList("a.*", ".*berry"); // matches strings starting with 'a' or ending with 'berry'
        StringCollectionUtil.retainMatching(values, patterns);
        List<String> expected = Arrays.asList("apple", "apricot", "blueberry");
        assertEquals("Values should be reduced to those matching the patterns", expected, values);

        // Scenario 2: empty pattern collection – values must stay unchanged
        List<String> valuesNoPattern = new ArrayList<>(Arrays.asList("x", "y", "z"));
        List<String> emptyPatterns = Collections.emptyList();
        StringCollectionUtil.retainMatching(valuesNoPattern, emptyPatterns);
        List<String> expectedNoChange = Arrays.asList("x", "y", "z");
        assertEquals("When patterns are empty, values should remain unchanged", expectedNoChange, valuesNoPattern);

        // Scenario 3: patterns that match nothing – result should be an empty collection
        List<String> valuesNoMatch = new ArrayList<>(Arrays.asList("cat", "dog"));
        List<String> nonMatchingPatterns = Arrays.asList("elephant", ".*lion.*");
        StringCollectionUtil.retainMatching(valuesNoMatch, nonMatchingPatterns);
        assertTrue("When no values match any pattern, the collection should be empty", valuesNoMatch.isEmpty());
    }
}
