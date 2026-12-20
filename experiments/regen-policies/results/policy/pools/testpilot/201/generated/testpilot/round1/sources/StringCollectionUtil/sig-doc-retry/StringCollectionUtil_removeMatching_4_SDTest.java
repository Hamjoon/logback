package ch.qos.logback.core.util;

import ch.qos.logback.core.util.StringCollectionUtil;
import org.junit.Test;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StringCollectionUtil_removeMatching_4_SDTest {

    @Test
    public void testRemoveMatching() {
        // Arrange: a collection of values and a collection of regex patterns
        Collection<String> values = new ArrayList<>(Arrays.asList(
                "apple", "banana", "cherry", "date", "elderberry"
        ));
        Collection<String> patterns = Arrays.asList(
                "a.*",      // strings that start with 'a'
                ".*e$"      // strings that end with 'e'
        );

        // Act: invoke the method under test
        StringCollectionUtil.removeMatching(values, patterns);

        // Assert: only the strings that do NOT match any pattern remain
        // Expected remaining strings: "banana", "cherry", "elderberry"
        assertThat(values, containsInAnyOrder("banana", "cherry", "elderberry"));
        assertEquals(3, values.size());

        // Also verify that the patterns collection was not modified
        assertThat(patterns, contains("a.*", ".*e$"));
    }
}
