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
public class StringCollectionUtil_retainMatching_2_SDTest {

    @Test
    public void testRetainMatching() {
        // Arrange: a collection of values and a collection of regex patterns
        Collection<String> values = new ArrayList<>(Arrays.asList(
                "apple",   // matches ".*a.*"
                "banana",  // matches ".*a.*"
                "cherry",  // matches none
                "date"     // matches ".*e$"
        ));
        Collection<String> patterns = Arrays.asList(
                ".*a.*",   // any string containing 'a'
                ".*e$"     // any string ending with 'e'
        );

        // Act: invoke the method under test
        StringCollectionUtil.retainMatching(values, patterns);

        // Assert: only the matching values remain, order is not guaranteed
        assertThat(values, Matchers.containsInAnyOrder("apple", "banana", "date"));
        // Additionally verify the size is exactly 3
        assertEquals(3, values.size());
    }
}
