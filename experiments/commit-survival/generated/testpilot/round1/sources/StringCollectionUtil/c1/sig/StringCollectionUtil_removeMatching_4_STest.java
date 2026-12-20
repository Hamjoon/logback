package ch.qos.logback.core.util;

import ch.qos.logback.core.util.StringCollectionUtil;
import org.junit.Test;
import static org.junit.Assert.*;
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
                "date"     // matches the second pattern
        ));

        // Patterns are regular expressions.
        // 1) ^a.*   – strings that start with 'a'
        // 2) .*e$   – strings that end with 'e'
        Collection<String> patterns = Arrays.asList("^a.*", ".*e$");

        // Invoke the method under test.
        StringCollectionUtil.removeMatching(values, patterns);

        // Expected result: only the strings that did NOT match any pattern remain.
        List<String> expected = Arrays.asList("banana", "cherry");

        // Verify that the collection was mutated correctly.
        assertEquals("The collection should contain only non‑matching elements",
                expected, values);
    }
}
