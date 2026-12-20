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
        // ---- scenario 1: patterns match a subset of values ----
        List<String> values = new ArrayList<>(Arrays.asList("apple", "banana", "apricot", "cherry"));
        Collection<String> patterns = Arrays.asList("a.*", ".*y"); // start with 'a' OR end with 'y'

        StringCollectionUtil.retainMatching(values, patterns);

        // Expected: only the strings that satisfy at least one pattern, preserving original order
        List<String> expected = Arrays.asList("apple", "apricot", "cherry");
        assertThat(values, Matchers.contains(expected.toArray()));

        // ---- scenario 2: empty pattern collection should leave values untouched ----
        List<String> values2 = new ArrayList<>(Arrays.asList("dog", "cat", "mouse"));
        Collection<String> emptyPatterns = new ArrayList<>(); // no patterns

        StringCollectionUtil.retainMatching(values2, emptyPatterns);

        // No change expected
        assertThat(values2, Matchers.contains("dog", "cat", "mouse"));
    }
}
