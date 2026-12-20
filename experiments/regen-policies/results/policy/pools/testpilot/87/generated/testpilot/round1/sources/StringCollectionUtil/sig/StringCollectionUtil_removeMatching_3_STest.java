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
 * Tests for {@link StringCollectionUtil#removeMatching(Collection, String...)}.
 */
public class StringCollectionUtil_removeMatching_3_STest {

    @Test
    public void testRemoveMatching() {
        // Prepare a mutable collection with a mixture of values.
        Collection<String> values = new ArrayList<>(Arrays.asList(
                "apple",   // should stay
                "banana",  // matches "b*"
                "cherry",  // should stay
                "date",    // matches "d*"
                "elderberry" // should stay
        ));

        // Apply removal with wildcard patterns.
        StringCollectionUtil.removeMatching(values, "b*", "d*");

        // Verify that only the expected elements remain.
        assertThat(values, Matchers.containsInAnyOrder("apple", "cherry", "elderberry"));

        // Verify that calling the method with a pattern that matches nothing leaves the collection unchanged.
        StringCollectionUtil.removeMatching(values, "z*");
        assertThat(values, Matchers.containsInAnyOrder("apple", "cherry", "elderberry"));

        // Verify that an exact match pattern removes the exact element.
        StringCollectionUtil.removeMatching(values, "cherry");
        assertThat(values, Matchers.containsInAnyOrder("apple", "elderberry"));
    }
}
