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

public class StringCollectionUtil_removeMatching_4_SBDTest {

    @Test
    public void testRemoveMatching() {
        // Prepare a mutable collection of values
        List<String> values = new ArrayList<>(Arrays.asList(
                "apple", "banana", "apricot", "blueberry", "cherry"
        ));

        // Patterns: one that matches strings starting with 'a', another that matches strings ending with 'berry'
        Collection<String> patterns = Arrays.asList("a.*", ".*berry");

        // Invoke the method under test
        StringCollectionUtil.removeMatching(values, patterns);

        // Expected: only the elements that do NOT match any pattern remain
        List<String> expected = Arrays.asList("banana", "cherry");

        // Verify that the collection was mutated correctly
        assertEquals("The resulting collection should contain only non‑matching elements",
                expected, values);

        // Additional sanity checks using Hamcrest matchers
        assertThat(values, Matchers.containsInAnyOrder("banana", "cherry"));
        assertThat(values, Matchers.not(Matchers.hasItem("apple")));
        assertThat(values, Matchers.not(Matchers.hasItem("apricot")));
        assertThat(values, Matchers.not(Matchers.hasItem("blueberry")));
    }
}
