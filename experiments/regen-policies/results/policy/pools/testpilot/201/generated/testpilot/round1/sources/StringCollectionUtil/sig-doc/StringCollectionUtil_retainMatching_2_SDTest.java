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
 * Tests for {@link StringCollectionUtil#retainMatching(Collection, Collection)}.
 */
public class StringCollectionUtil_retainMatching_2_SDTest {

    @Test
    public void testRetainMatching() {
        // Arrange: a collection of values and a collection of regex patterns
        List<String> values = new ArrayList<>(Arrays.asList(
                "apple",      // matches "a.*"
                "banana",     // matches none
                "apricot",   // matches "a.*"
                "blueberry", // matches ".*berry"
                "cherry"      // matches none
        ));

        Collection<String> patterns = Arrays.asList(
                "a.*",        // strings starting with 'a'
                ".*berry"    // strings ending with 'berry'
        );

        // Act: retain only those values that match at least one pattern
        StringCollectionUtil.retainMatching(values, patterns);

        // Assert: the collection should contain only the matching elements,
        // and the original collection should have been mutated in‑place.
        assertThat("Values after retainMatching should contain only matching strings",
                values,
                Matchers.containsInAnyOrder("apple", "apricot", "blueberry"));
        // Ensure the size reflects only the retained elements
        assertEquals(3, values.size());
    }
}
