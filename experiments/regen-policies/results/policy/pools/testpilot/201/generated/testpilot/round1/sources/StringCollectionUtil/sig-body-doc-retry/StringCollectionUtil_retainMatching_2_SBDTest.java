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

public class StringCollectionUtil_retainMatching_2_SBDTest {

    @Test
    public void testRetainMatching() {
        // ---- Scenario 1: patterns match a subset of values ----
        List<String> values = new ArrayList<>(Arrays.asList("apple", "banana", "apricot", "cherry"));
        Collection<String> patterns = Arrays.asList("a.*", ".*y"); // starts with 'a' OR ends with 'y'

        StringCollectionUtil.retainMatching(values, patterns);

        // Expected: "apple" (a.*), "banana" (.*y), "apricot" (a.*)
        // The implementation may not preserve the original order, so we assert the presence of all expected items
        // regardless of order.
        assertThat(values, Matchers.containsInAnyOrder("apple", "banana", "apricot"));

        // ---- Scenario 2: empty pattern collection should leave values untouched ----
        List<String> values2 = new ArrayList<>(Arrays.asList("x", "y", "z"));
        Collection<String> emptyPatterns = new ArrayList<>();

        // Keep a copy for later comparison
        List<String> before = new ArrayList<>(values2);
        StringCollectionUtil.retainMatching(values2, emptyPatterns);

        // No change expected
        assertEquals(before, values2);
    }
}
