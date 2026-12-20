package ch.qos.logback.core.util;

import ch.qos.logback.core.util.StringCollectionUtil;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link StringCollectionUtil#removeMatching(java.util.Collection, String[])}.
 */
public class StringCollectionUtil_removeMatching_3_SDTest {

    @Test
    public void testRemoveMatching() {
        // Initial collection with values that should be removed by the patterns
        List<String> values = new ArrayList<>(Arrays.asList(
                "foobar",   // matches both patterns
                "foo123",   // matches "foo.*"
                "test",     // matches none
                "bar",      // matches ".*bar"
                "baz"       // matches none
        ));

        // Patterns: any string starting with "foo" or ending with "bar"
        String[] patterns = new String[] { "foo.*", ".*bar" };

        // Invoke the method under test
        StringCollectionUtil.removeMatching(values, patterns);

        // After removal only the non‑matching elements should remain, preserving order
        assertEquals(Arrays.asList("test", "baz"), values);

        // --------------------------------------------------------------------
        // Additional check in the same test: an empty pattern array must leave
        // the collection untouched.
        List<String> untouched = new ArrayList<>(Arrays.asList("alpha", "beta"));
        StringCollectionUtil.removeMatching(untouched, new String[0]);
        assertEquals(Arrays.asList("alpha", "beta"), untouched);
    }
}
