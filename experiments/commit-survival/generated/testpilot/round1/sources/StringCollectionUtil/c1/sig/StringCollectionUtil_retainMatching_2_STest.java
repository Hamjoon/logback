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
        // Prepare a collection of values containing both matching and non‑matching entries.
        Collection<String> values = new ArrayList<>(Arrays.asList(
                "foobar",   // should match "foo.*"
                "foo123",   // should match "foo.*"
                "bar",      // should match "bar"
                "baz",      // should NOT match any pattern
                "qux"       // should NOT match any pattern
        ));

        // Patterns: a simple regex that matches any string starting with "foo"
        // and an exact match for "bar".
        Collection<String> patterns = Arrays.asList("foo.*", "bar");

        // Invoke the method under test.
        StringCollectionUtil.retainMatching(values, patterns);

        // Verify that only the matching elements remain.
        assertThat("Resulting collection should contain exactly the matching strings",
                values,
                Matchers.containsInAnyOrder("foobar", "foo123", "bar"));
        // Also verify the size to guard against accidental duplicates.
        assertEquals("Resulting collection should have size 3", 3, values.size());
    }
}
