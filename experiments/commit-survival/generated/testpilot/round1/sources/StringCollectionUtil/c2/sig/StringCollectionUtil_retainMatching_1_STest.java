package ch.qos.logback.core.util;

import ch.qos.logback.core.util.StringCollectionUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

// ch.qos.logback.core.util.StringCollectionUtil
// public static void retainMatching(Collection<String> values, String... patterns)
public class StringCollectionUtil_retainMatching_1_STest {

    @Test
    public void testRetainMatching() {
        // Scenario 1: simple prefix wildcard
        List<String> list1 = new ArrayList<>(Arrays.asList("apple", "banana", "apricot", "cherry"));
        StringCollectionUtil.retainMatching(list1, "a*");
        assertThat(list1, Matchers.containsInAnyOrder("apple", "apricot"));

        // Scenario 2: multiple patterns, overlapping matches
        List<String> list2 = new ArrayList<>(Arrays.asList("foo", "bar", "baz"));
        StringCollectionUtil.retainMatching(list2, "b*", "*z");
        // "bar" matches "b*", "baz" matches both "b*" and "*z"
        assertThat(list2, Matchers.containsInAnyOrder("bar", "baz"));

        // Scenario 3: no patterns supplied – collection should be emptied
        List<String> list3 = new ArrayList<>(Arrays.asList("x", "y"));
        StringCollectionUtil.retainMatching(list3);
        assertTrue("Collection should be empty when no patterns are provided", list3.isEmpty());
    }
}
