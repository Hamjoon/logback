package ch.qos.logback.core.util;

import ch.qos.logback.core.util.StringCollectionUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;

/**
 * Tests for {@link StringCollectionUtil#removeMatching(Collection, Collection)}.
 */
public class StringCollectionUtil_removeMatching_4_STest {

    @Test
    public void testRemoveMatching() {
        // Prepare a mutable collection of values.
        Collection<String> values = new ArrayList<>(Arrays.asList(
                "apple", "banana", "cherry", "date", "elderberry"
        ));

        // Prepare patterns that should match some of the values.
        Collection<String> patterns = new ArrayList<>(Arrays.asList(
                "banana", "date", "fig"   // "fig" does not exist in values
        ));

        // Invoke the method under test.
        StringCollectionUtil.removeMatching(values, patterns);

        // Verify that only the matching entries have been removed.
        assertThat(values, Matchers.containsInAnyOrder("apple", "cherry", "elderberry"));
        assertEquals("Expected 3 elements after removal", 3, values.size());

        // Ensure the patterns collection has not been altered.
        assertThat(patterns, Matchers.containsInAnyOrder("banana", "date", "fig"));
        assertEquals("Patterns collection should remain unchanged", 3, patterns.size());
    }
}
