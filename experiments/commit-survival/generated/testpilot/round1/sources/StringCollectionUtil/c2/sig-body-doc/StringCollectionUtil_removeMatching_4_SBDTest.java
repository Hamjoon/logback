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

/**
 * Tests for {@link StringCollectionUtil#removeMatching(Collection, Collection)}.
 */
public class StringCollectionUtil_removeMatching_4_SBDTest {

    @Test
    public void testRemoveMatching() {
        // Arrange: a mutable collection of values and a collection of regex patterns
        List<String> values = new ArrayList<>(Arrays.asList(
                "apple",   // matches pattern "a.*"
                "banana",  // does NOT match any pattern
                "cherry",  // does NOT match any pattern
                "date"     // matches pattern ".*e$"
        ));
        Collection<String> patterns = Arrays.asList(
                "a.*",     // strings that start with 'a'
                ".*e$"     // strings that end with 'e'
        );

        // Act: invoke the method under test
        StringCollectionUtil.removeMatching(values, patterns);

        // Assert: only the non‑matching elements remain, order is not important
        assertThat(values, Matchers.containsInAnyOrder("banana", "cherry"));
        // Also verify that the original collection was mutated (size reduced)
        assertEquals(2, values.size());
    }
}
