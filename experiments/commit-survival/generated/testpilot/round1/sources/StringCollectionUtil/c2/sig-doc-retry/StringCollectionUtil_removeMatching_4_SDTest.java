package ch.qos.logback.core.util;

import ch.qos.logback.core.util.StringCollectionUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link StringCollectionUtil#removeMatching(java.util.Collection, java.util.Collection)}.
 */
public class StringCollectionUtil_removeMatching_4_SDTest {

    @Test
    public void testRemoveMatching() {
        // Scenario 1: patterns that actually match some values
        List<String> values = new ArrayList<>(Arrays.asList(
                "apple", "banana", "cherry", "date", "elderberry"));
        List<String> patterns = Arrays.asList("a.*", ".*e$"); // starts with 'a' OR ends with 'e'

        StringCollectionUtil.removeMatching(values, patterns);

        // Expected: only the strings that do NOT match any pattern remain
        // "apple" matches "a.*", "date" matches ".*e$", the rest stay.
        List<String> expected = Arrays.asList("banana", "cherry", "elderberry");
        assertThat("Values after removal should contain only non‑matching elements",
                values, Matchers.containsInAnyOrder(expected.toArray()));

        // Scenario 2: empty pattern collection – nothing should be removed
        List<String> values2 = new ArrayList<>(Arrays.asList("foo", "bar"));
        StringCollectionUtil.removeMatching(values2, Collections.emptyList());

        assertThat("When patterns are empty, the original collection must stay unchanged",
                values2, Matchers.containsInAnyOrder("foo", "bar"));
    }
}
