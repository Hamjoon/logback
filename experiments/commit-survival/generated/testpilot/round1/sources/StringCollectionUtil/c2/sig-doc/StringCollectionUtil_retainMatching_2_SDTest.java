package ch.qos.logback.core.util;

import ch.qos.logback.core.util.StringCollectionUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class StringCollectionUtil_retainMatching_2_SDTest {

    @Test
    public void testRetainMatching() {
        // Scenario 1: some values match the supplied regex patterns
        List<String> values = new ArrayList<>(Arrays.asList(
                "apple", "banana", "apricot", "cherry"));
        Collection<String> patterns = Arrays.asList(".*ap.*", "ba.*");

        StringCollectionUtil.retainMatching(values, patterns);

        // Expected: "apple", "banana", "apricot" (order preserved)
        List<String> expected = Arrays.asList("apple", "banana", "apricot");
        assertEquals("Values should be filtered to only those matching the patterns",
                expected, values);

        // Scenario 2: no values match any pattern → collection becomes empty
        List<String> values2 = new ArrayList<>(Arrays.asList("dog", "cat"));
        Collection<String> patterns2 = Collections.singleton("elephant");

        StringCollectionUtil.retainMatching(values2, patterns2);

        assertTrue("When no pattern matches, the collection should be empty", values2.isEmpty());
    }
}
