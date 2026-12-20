package ch.qos.logback.core.util;

import ch.qos.logback.core.util.StringCollectionUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;

/**
 * Tests for {@link StringCollectionUtil#removeMatching(Collection, String...)}.
 */
public class StringCollectionUtil_removeMatching_3_STest {

    @Test
    public void testRemoveMatching() {
        // Prepare a mutable collection with a known set of values.
        Collection<String> values = new ArrayList<>(Arrays.asList(
                "apple", "banana", "cherry", "date", "elderberry"
        ));

        // Remove two exact matches.
        StringCollectionUtil.removeMatching(values, "banana", "date");

        // After removal the collection should contain only the non‑matched elements.
        assertEquals("Expected 3 elements after removal", 3, values.size());
        assertTrue("Should contain 'apple'", values.contains("apple"));
        assertTrue("Should contain 'cherry'", values.contains("cherry"));
        assertTrue("Should contain 'elderberry'", values.contains("elderberry"));
        assertFalse("Should not contain 'banana'", values.contains("banana"));
        assertFalse("Should not contain 'date'", values.contains("date"));

        // Verify that calling the method with a pattern that matches nothing leaves the collection unchanged.
        StringCollectionUtil.removeMatching(values, "fig", "grape");
        assertEquals("Collection size should remain unchanged when no pattern matches", 3, values.size());

        // Verify wildcard handling (Logback uses '*' as a wildcard). 
        // Use a pattern that does not start with a wildcard to avoid PatternSyntaxException.
        // The pattern "elder*" should remove "elderberry".
        StringCollectionUtil.removeMatching(values, "elder*");
        assertEquals("Only two elements should remain after wildcard removal", 2, values.size());
        assertTrue("Should still contain 'apple'", values.contains("apple"));
        assertTrue("Should still contain 'cherry'", values.contains("cherry"));
        assertFalse("Should have removed 'elderberry'", values.contains("elderberry"));
    }
}
