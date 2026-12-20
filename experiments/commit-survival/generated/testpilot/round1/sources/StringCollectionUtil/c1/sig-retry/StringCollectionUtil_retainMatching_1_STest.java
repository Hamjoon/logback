package ch.qos.logback.core.util;

import ch.qos.logback.core.util.StringCollectionUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class StringCollectionUtil_retainMatching_1_STest {

    @Test
    public void testRetainMatching() {
        // Initial collection with a mix of matching and non‑matching strings
        List<String> values = new ArrayList<>(Arrays.asList(
                "foo1", "foo2", "bar", "baz", "qux"
        ));

        // Retain only entries that match the given patterns
        StringCollectionUtil.retainMatching(values, "foo*", "baz");

        // Verify that only the matching elements remain.
        // The order is not guaranteed by retainMatching, so we check for any order.
        assertThat(values, Matchers.containsInAnyOrder("foo1", "foo2", "baz"));
        assertEquals(3, values.size());

        // When no patterns are supplied the collection should be cleared
        List<String> emptyPattern = new ArrayList<>(Arrays.asList("a", "b"));
        StringCollectionUtil.retainMatching(emptyPattern);
        assertTrue(emptyPattern.isEmpty());

        // When a null pattern array is supplied the collection should also be cleared
        List<String> nullPattern = new ArrayList<>(Arrays.asList("x", "y"));
        StringCollectionUtil.retainMatching(nullPattern, (String[]) null);
        assertTrue(nullPattern.isEmpty());
    }
}
