package ch.qos.logback.core.util;

import ch.qos.logback.core.util.StringCollectionUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.*;

public class StringCollectionUtil_removeMatching_4_SDTest {

    @Test
    public void testRemoveMatching() {
        // Prepare a collection with values that should be removed by the given regex patterns
        List<String> values = new ArrayList<>(Arrays.asList(
                "apple",      // matches "^a.*"
                "banana",    // does NOT match any pattern
                "apricot",   // matches "^a.*"
                "blueberry", // matches ".*berry$"
                "cherry"     // does NOT match any pattern
        ));

        // Patterns: strings starting with 'a' OR strings ending with 'berry'
        List<String> patterns = Arrays.asList("^a.*", ".*berry$");

        // Invoke the method under test
        StringCollectionUtil.removeMatching(values, patterns);

        // After removal only the non‑matching entries should remain
        List<String> expected = Arrays.asList("banana", "cherry");
        assertEquals("Values not correctly filtered by patterns", expected, values);

        // Additional check: an empty pattern collection must leave the source unchanged
        List<String> values2 = new ArrayList<>(Arrays.asList("dog", "cat"));
        StringCollectionUtil.removeMatching(values2, Collections.emptyList());
        assertEquals("Empty pattern list should not modify collection", 
                     Arrays.asList("dog", "cat"), values2);
    }
}
