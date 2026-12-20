package ch.qos.logback.core.util;

import ch.qos.logback.core.util.StringCollectionUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link StringCollectionUtil#removeMatching(java.util.Collection, String...)}.
 */
public class StringCollectionUtil_removeMatching_3_SBTest {

    @Test
    public void testRemoveMatching() {
        // Prepare a mutable collection with a mix of values.
        List<String> values = new ArrayList<>(Arrays.asList(
                "apple",   // matches "a.*"
                "banana",  // does NOT match any pattern
                "apricot", // matches "a.*"
                "cherry"   // matches ".*erry"
        ));

        // Patterns that should cause removal of the three matching entries.
        // The original test used "*erry" which is not a valid regular expression.
        // Replace wildcard‑style patterns with proper regex equivalents.
        String[] patterns = new String[] { "a.*", ".*erry" };

        // Invoke the method under test.
        StringCollectionUtil.removeMatching(values, patterns);

        // Verify that only the non‑matching element remains.
        assertEquals("Exactly one element should remain after removal", 1, values.size());
        assertTrue("The remaining element should be 'banana'", values.contains("banana"));
    }
}
