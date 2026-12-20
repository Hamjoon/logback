package ch.qos.logback.core.util;

import ch.qos.logback.core.util.StringCollectionUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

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
                "foobar",   // matches "foo.*"
                "foo123",   // matches "foo.*"
                "baz",      // matches none
                "bar",      // matches "bar"
                "qux"       // matches none
        ));

        Collection<String> patterns = Arrays.asList(
                "foo.*",    // matches any string starting with "foo"
                "bar"       // matches exactly "bar"
        );

        // Act: invoke the method under test
        StringCollectionUtil.retainMatching(values, patterns);

        // Assert: only the matching values remain, order is not guaranteed
        assertThat(values, Matchers.containsInAnyOrder("foobar", "foo123", "bar"));
        // Also verify that the size is exactly 3
        assertEquals(3, values.size());
    }
}
