package ch.qos.logback.core.util;

import ch.qos.logback.core.util.StringCollectionUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.*;

public class StringCollectionUtil_retainMatching_2_SBDTest {

    @Test
    public void testRetainMatching() {
        // Prepare a collection of values and a collection of regex patterns.
        List<String> values = new ArrayList<>(Arrays.asList(
                "apple", "banana", "apricot", "cherry", "date"));
        List<String> patterns = Arrays.asList(
                "a.*",          // matches strings starting with 'a'
                ".*rry",        // matches strings ending with 'rry'
                "d.t."         // matches 'date' (dot matches any character)
        );

        // Invoke the method under test.
        StringCollectionUtil.retainMatching(values, patterns);

        // Verify that only the values matching at least one pattern remain.
        assertThat(values, Matchers.containsInAnyOrder("apple", "apricot", "cherry", "date"));

        // -----------------------------------------------------------------
        // Verify the edge‑case where the pattern collection is empty:
        // the original values collection should stay untouched.
        List<String> values2 = new ArrayList<>(Arrays.asList("dog", "cat", "mouse"));
        List<String> emptyPatterns = Collections.emptyList();

        StringCollectionUtil.retainMatching(values2, emptyPatterns);

        // No modification expected.
        assertThat(values2, Matchers.containsInAnyOrder("dog", "cat", "mouse"));
    }
}
