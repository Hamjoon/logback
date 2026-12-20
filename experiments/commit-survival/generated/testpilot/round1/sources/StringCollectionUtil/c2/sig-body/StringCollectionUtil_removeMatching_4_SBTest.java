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
public class StringCollectionUtil_removeMatching_4_SBTest {

    @Test
    public void testRemoveMatching() {
        // Prepare a mutable collection of values.
        List<String> values = new ArrayList<>(Arrays.asList(
                "apple",      // matches pattern "a.*"
                "banana",    // does NOT match any pattern
                "apricot",   // matches pattern "a.*"
                "blueberry"  // matches pattern ".*berry"
        ));

        // Patterns: any string starting with 'a' OR any string ending with 'berry'.
        Collection<String> patterns = Arrays.asList("a.*", ".*berry");

        // Invoke the method under test.
        StringCollectionUtil.removeMatching(values, patterns);

        // After removal only "banana" should remain.
        assertThat("Only non‑matching elements should stay in the collection",
                values, Matchers.contains("banana"));
    }
}
