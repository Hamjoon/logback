package ch.qos.logback.core.util;

import ch.qos.logback.core.util.StringCollectionUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.*;

public class StringCollectionUtil_removeMatching_4_SBDTest {

    @Test
    public void testRemoveMatching() {
        // Initial collection with a mix of values that should and should not match the patterns
        List<String> values = new ArrayList<>(Arrays.asList(
                "apple",   // matches both "a.*" and ".*e$"
                "banana",  // matches none
                "cherry",  // matches none
                "date",    // matches ".*e$"
                "apricot"  // matches "a.*"
        ));

        // Patterns: strings starting with 'a' OR ending with 'e'
        List<String> patterns = Arrays.asList("a.*", ".*e$");

        // Invoke the method under test
        StringCollectionUtil.removeMatching(values, patterns);

        // After removal only "banana" and "cherry" should remain (order is not guaranteed)
        List<String> expectedRemaining = Arrays.asList("banana", "cherry");
        assertThat(values, Matchers.containsInAnyOrder(expectedRemaining.toArray()));

        // -----------------------------------------------------------------
        // Additional check: when the pattern collection is empty, nothing is removed
        List<String> values2 = new ArrayList<>(Arrays.asList("foo", "bar"));
        List<String> emptyPatterns = Collections.emptyList();

        StringCollectionUtil.removeMatching(values2, emptyPatterns);

        // The collection should be unchanged
        assertThat(values2, Matchers.containsInAnyOrder("foo", "bar"));
    }
}
