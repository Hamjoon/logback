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
public class StringCollectionUtil_removeMatching_4_STest {

    @Test
    public void testRemoveMatching() {
        // Prepare a mutable collection of values.
        List<String> values = new ArrayList<>(Arrays.asList(
                "apple",   // matches both patterns
                "banana",  // does not match any pattern
                "cherry",  // does not match any pattern
                "date"     // matches the ".*e" pattern
        ));

        // Patterns are regular expressions.
        Collection<String> patterns = Arrays.asList("a.*", ".*e");

        // Invoke the method under test.
        StringCollectionUtil.removeMatching(values, patterns);

        // Verify that only the non‑matching elements remain.
        assertThat(values, Matchers.containsInAnyOrder("banana", "cherry"));

        // Ensure the patterns collection was not altered.
        assertEquals(2, patterns.size());
        assertTrue(patterns.contains("a.*"));
        assertTrue(patterns.contains(".*e"));
    }
}
