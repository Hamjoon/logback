package ch.qos.logback.core.util;

import ch.qos.logback.core.util.StringCollectionUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link StringCollectionUtil#removeMatching(java.util.Collection, String...)}.
 */
public class StringCollectionUtil_removeMatching_3_SBTest {

    @Test
    public void testRemoveMatching() {
        // Arrange: a mutable collection containing several distinct strings
        List<String> values = new ArrayList<>(Arrays.asList(
                "alpha", "bravo", "charlie", "delta", "echo"
        ));

        // Act: remove the entries that match the supplied patterns
        StringCollectionUtil.removeMatching(values, "bravo", "delta");

        // Assert: only the non‑matching elements remain, order is preserved
        assertEquals("Unexpected collection size after removal", 3, values.size());
        assertThat(values, Matchers.contains("alpha", "charlie", "echo"));
        // Also verify that the removed elements are indeed absent
        assertFalse("Removed element 'bravo' should not be present", values.contains("bravo"));
        assertFalse("Removed element 'delta' should not be present", values.contains("delta"));
    }
}
