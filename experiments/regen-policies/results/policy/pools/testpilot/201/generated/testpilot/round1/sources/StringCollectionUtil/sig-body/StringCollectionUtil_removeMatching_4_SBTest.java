package ch.qos.logback.core.util;

import ch.qos.logback.core.util.StringCollectionUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Arrays;

public class StringCollectionUtil_removeMatching_4_SBTest {

    @Test
    public void testRemoveMatching() {
        // Prepare a mutable collection of values
        Collection<String> values = new ArrayList<>(Arrays.asList(
                "apple", "banana", "apricot", "blueberry"
        ));

        // Patterns: strings starting with 'a' and strings ending with 'berry'
        Collection<String> patterns = Arrays.asList("a.*", ".*berry");

        // Invoke the method under test
        StringCollectionUtil.removeMatching(values, patterns);

        // After removal only "banana" should remain
        assertThat(values, Matchers.contains("banana"));

        // Ensure the patterns collection has not been altered
        assertThat(patterns, Matchers.contains("a.*", ".*berry"));
    }
}
