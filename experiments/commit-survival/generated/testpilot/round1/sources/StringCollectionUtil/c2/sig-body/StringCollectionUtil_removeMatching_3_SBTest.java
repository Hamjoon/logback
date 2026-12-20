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
        // Prepare a mutable collection containing duplicate and non‑matching elements
        List<String> values = new ArrayList<>(Arrays.asList(
                "alpha",   // should stay
                "beta",    // should be removed (matches pattern)
                "gamma",   // should stay
                "beta",    // second occurrence, also removed
                "delta"    // does not match any pattern, should stay
        ));

        // Patterns: one that matches existing elements and one that does not
        String[] patterns = new String[] { "beta", "epsilon" };

        // Invoke the method under test
        StringCollectionUtil.removeMatching(values, patterns);

        // Verify that only the matching elements were removed
        assertEquals("Collection size after removal", 3, values.size());
        // The remaining elements should be exactly the ones that did not match
        assertThat(values, Matchers.containsInAnyOrder("alpha", "gamma", "delta"));
    }
}
