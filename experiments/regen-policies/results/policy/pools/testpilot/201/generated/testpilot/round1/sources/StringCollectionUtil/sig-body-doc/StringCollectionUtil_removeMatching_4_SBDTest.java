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

public class StringCollectionUtil_removeMatching_4_SBDTest {

    @Test
    public void testRemoveMatching() {
        // Arrange: a mutable collection of values and a collection of regex patterns
        List<String> values = new ArrayList<>(Arrays.asList(
                "apple",   // matches "a.*"
                "banana",  // does NOT match any pattern
                "apricot", // matches "a.*"
                "cherry"   // matches ".*rry"
        ));
        Collection<String> patterns = Arrays.asList("a.*", ".*rry");

        // Act: invoke the method under test
        StringCollectionUtil.removeMatching(values, patterns);

        // Assert: only the non‑matching element remains
        List<String> expected = Arrays.asList("banana");
        assertThat("Values after removal should contain only non‑matching entries",
                values, Matchers.containsInAnyOrder(expected.toArray()));

        // Additional sanity checks
        // The patterns collection must stay unchanged
        assertThat("Patterns collection must remain unchanged",
                patterns, Matchers.containsInAnyOrder("a.*", ".*rry"));

        // Calling the method with empty patterns must leave the collection untouched
        List<String> untouched = new ArrayList<>(values);
        StringCollectionUtil.removeMatching(values, new ArrayList<>());
        assertThat("Calling with empty patterns should not modify the collection",
                values, Matchers.containsInAnyOrder(untouched.toArray()));
    }
}
