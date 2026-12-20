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
        // Arrange: a mutable collection with several distinct strings
        List<String> values = new ArrayList<>(Arrays.asList(
                "apple",   // matches "a.*"
                "banana",  // matches none
                "cherry",  // matches ".*y"
                "date"     // matches none
        ));

        // Act: retain only those strings that match the supplied patterns.
        // The method expects regular‑expression patterns, so we use valid regexes.
        String[] patterns = new String[] { "a.*", ".*y" };
        StringCollectionUtil.retainMatching(values, patterns);

        // Assert: the collection should contain exactly the matching elements,
        // order is not guaranteed because retainMatching works on the supplied collection.
        assertThat(values, Matchers.containsInAnyOrder("apple", "cherry"));
        // Additionally verify that the size is as expected
        assertEquals(2, values.size());
    }
}
