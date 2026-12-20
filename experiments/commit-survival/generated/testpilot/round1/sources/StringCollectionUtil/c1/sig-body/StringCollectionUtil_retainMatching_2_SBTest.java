package ch.qos.logback.core.util;

import ch.qos.logback.core.util.StringCollectionUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

public class StringCollectionUtil_retainMatching_2_SBTest {

    @Test
    public void testRetainMatching() {
        // ---- Scenario 1: patterns are non‑empty and should filter the values ----
        List<String> values = new ArrayList<>(Arrays.asList("apple", "banana", "cherry", "date"));
        Collection<String> patterns = Arrays.asList("a.*", ".*e"); // matches strings starting with 'a' or ending with 'e'

        // invoke the method under test
        StringCollectionUtil.retainMatching(values, patterns);

        // Expected values after retainMatching: apple, banana, date (order preserved)
        List<String> expected = Arrays.asList("apple", "banana", "date");
        assertThat("Values should be filtered according to the patterns", values, Matchers.contains(expected.toArray()));

        // ---- Scenario 2: patterns collection is empty, values must remain unchanged ----
        List<String> values2 = new ArrayList<>(Arrays.asList("one", "two", "three"));
        Collection<String> emptyPatterns = new ArrayList<>(); // empty

        // invoke the method again with empty patterns
        StringCollectionUtil.retainMatching(values2, emptyPatterns);

        // No change expected
        assertThat("When patterns are empty, the original collection must stay unchanged",
                values2, Matchers.contains("one", "two", "three"));
    }
}
