package ch.qos.logback.core.util;

import ch.qos.logback.core.util.StringCollectionUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class StringCollectionUtil_removeMatching_4_SDTest {

    @Test
    public void testRemoveMatching() {
        // Arrange: a collection of values and a collection of regex patterns
        List<String> values = new ArrayList<>(Arrays.asList(
                "apple",   // matches "^a.*"
                "banana",  // does NOT match any pattern
                "apricot", // matches "^a.*"
                "cherry"   // matches ".*rry$"
        ));
        List<String> patterns = new ArrayList<>(Arrays.asList(
                "^a.*",    // any string starting with 'a'
                ".*rry$"   // any string ending with 'rry'
        ));

        // Act: invoke the method under test
        StringCollectionUtil.removeMatching(values, patterns);

        // Assert: only the non‑matching element should remain
        List<String> expectedRemaining = Collections.singletonList("banana");
        assertEquals("Values after removal should contain only the non‑matching element",
                expectedRemaining, values);

        // Also assert that the patterns collection itself is untouched
        List<String> expectedPatterns = Arrays.asList("^a.*", ".*rry$");
        assertEquals("Patterns collection should remain unchanged", expectedPatterns, patterns);
    }
}
