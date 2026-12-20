package ch.qos.logback.core.util;

import ch.qos.logback.core.util.StringCollectionUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Tests for {@link StringCollectionUtil#retainMatching(Collection, String...)}.
 */
public class StringCollectionUtil_retainMatching_1_SBTest {

    @Test
    public void testRetainMatching() {
        // Prepare a mutable collection with a mix of values
        List<String> values = new ArrayList<>();
        values.add("apple");
        values.add("banana");
        values.add("apricot");
        values.add("cherry");
        values.add("application");

        // Patterns: keep strings that start with "ap" (wild‑card style) or end with "y"
        String[] patterns = new String[] { "ap*", "*y" };

        // Invoke the method under test – it should mutate the supplied collection
        StringCollectionUtil.retainMatching(values, patterns);

        // Expected values after filtering
        Collection<String> expected = List.of("apple", "apricot", "application", "cherry");

        // Verify that the collection was mutated in‑place and contains exactly the expected elements
        assertThat("The collection should contain only the matching strings",
                values, Matchers.containsInAnyOrder(expected.toArray()));

        // Also verify that the size matches the expected number of retained elements
        assertEquals("Unexpected number of retained elements", expected.size(), values.size());
    }
}
