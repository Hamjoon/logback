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
        // Prepare a mutable collection with a mix of values.
        Collection<String> values = new ArrayList<>(Arrays.asList(
                "apple", "banana", "apricot", "cherry", "blueberry"
        ));

        // Apply a pattern that should match the two entries starting with "ap".
        // StringCollectionUtil uses regular‑expression matching, so we need "ap.*"
        // to mean “starts with ap”.
        StringCollectionUtil.removeMatching(values, "ap.*");

        // Verify that only the matching entries have been removed.
        assertEquals("Expected 3 elements after removal", 3, values.size());
        assertTrue("banana should remain", values.contains("banana"));
        assertTrue("cherry should remain", values.contains("cherry"));
        assertTrue("blueberry should remain", values.contains("blueberry"));
        assertFalse("apple should have been removed", values.contains("apple"));
        assertFalse("apricot should have been removed", values.contains("apricot"));

        // Apply a second pattern that matches nothing – collection should stay unchanged.
        StringCollectionUtil.removeMatching(values, "zz.*");
        assertEquals("No elements should be removed when pattern matches nothing", 3, values.size());

        // Apply patterns that match the remaining items.
        // ".*berry" matches "blueberry" and "b.*" matches "banana" and "cherry".
        StringCollectionUtil.removeMatching(values, ".*berry", "b.*");
        assertTrue("All elements should be removed", values.isEmpty());
    }
}
