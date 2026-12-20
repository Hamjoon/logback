package ch.qos.logback.core.util;

import ch.qos.logback.core.util.StringCollectionUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;

/**
 * Tests for {@link StringCollectionUtil#removeMatching(Collection, String[])}.
 */
public class StringCollectionUtil_removeMatching_3_SDTest {

    @Test
    public void testRemoveMatching() {
        // Prepare a collection containing values that both match and do not match the patterns
        Collection<String> values = new ArrayList<>(Arrays.asList(
                "foobar",   // matches both "foo.*" and ".*bar"
                "foo123",   // matches "foo.*"
                "test",     // matches none
                "bar",      // matches ".*bar"
                "baz"       // matches none
        ));

        // Define regex patterns: one that matches strings starting with "foo"
        // and another that matches strings ending with "bar"
        String[] patterns = {"foo.*", ".*bar"};

        // Invoke the method under test
        StringCollectionUtil.removeMatching(values, patterns);

        // After removal only the non‑matching elements should remain
        assertEquals("Only the non‑matching elements should stay in the collection", 2, values.size());
        assertTrue("Collection should contain 'test'", values.contains("test"));
        assertTrue("Collection should contain 'baz'", values.contains("baz"));
        assertFalse("Collection should not contain 'foobar'", values.contains("foobar"));
        assertFalse("Collection should not contain 'foo123'", values.contains("foo123"));
        assertFalse("Collection should not contain 'bar'", values.contains("bar"));
    }
}
