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
public class StringCollectionUtil_removeMatching_4_SBTest {

    @Test
    public void testRemoveMatching() {
        // Prepare a mutable collection of values.
        List<String> values = new ArrayList<>(Arrays.asList(
                "apple", "banana", "apricot", "blueberry", "cherry"
        ));

        // Patterns: strings starting with 'a' and strings ending with 'berry'.
        Collection<String> patterns = Arrays.asList("a.*", ".*berry");

        // Invoke the method under test.
        StringCollectionUtil.removeMatching(values, patterns);

        // Expected result: only the elements that do NOT match any pattern remain.
        List<String> expected = Arrays.asList("banana", "cherry");

        // Verify that the values collection has been mutated correctly.
        assertEquals("The collection should contain only non‑matching elements",
                expected, values);

        // Verify that the patterns collection is untouched.
        assertEquals("Patterns collection must remain unchanged",
                Arrays.asList("a.*", ".*berry"), patterns);
    }
}
