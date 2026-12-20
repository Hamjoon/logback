package ch.qos.logback.core.util;

import ch.qos.logback.core.util.StringCollectionUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;

/**
 * Tests for {@link StringCollectionUtil#retainMatching(Collection, Collection)}.
 */
public class StringCollectionUtil_retainMatching_2_STest {

    @Test
    public void testRetainMatching() {
        // Prepare a mutable collection of values
        Collection<String> values = new ArrayList<>(Arrays.asList(
                "apple",   // matches both patterns
                "banana",  // matches none
                "cherry",  // matches none
                "date"     // matches the second pattern
        ));

        // Patterns: strings starting with 'a' OR ending with 'e'
        Collection<String> patterns = Arrays.asList("a.*", ".*e");

        // Invoke the method under test
        StringCollectionUtil.retainMatching(values, patterns);

        // Verify that only the matching elements remain
        assertThat(values, Matchers.containsInAnyOrder("apple", "date"));
        assertEquals(2, values.size());
    }
}
