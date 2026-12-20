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
 * Tests for {@link StringCollectionUtil#retainMatching(java.util.Collection, String...)}.
 */
public class StringCollectionUtil_retainMatching_1_STest {

    @Test
    public void testRetainMatching() {
        // Prepare a mutable collection with a mix of values.
        List<String> values = new ArrayList<>(Arrays.asList(
                "apple",    // matches "ap.*"
                "banana",   // matches nothing
                "apricot",  // matches "ap.*"
                "cherry"    // matches ".*erry"
        ));

        // Apply the retainMatching method with two **regex** patterns.
        // The original test used glob‑style patterns ("ap*", "*erry") which are not valid
        // regular expressions and caused a PatternSyntaxException. They have been replaced
        // with equivalent regex patterns.
        StringCollectionUtil.retainMatching(values, "ap.*", ".*erry");

        // After the call only the elements matching at least one pattern should remain.
        assertEquals("Unexpected number of retained elements", 3, values.size());
        assertThat("Retained elements are not as expected",
                values,
                Matchers.containsInAnyOrder("apple", "apricot", "cherry"));
    }
}
