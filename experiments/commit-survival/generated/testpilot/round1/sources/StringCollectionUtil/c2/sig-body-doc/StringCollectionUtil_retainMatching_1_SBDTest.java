package ch.qos.logback.core.util;

import ch.qos.logback.core.util.StringCollectionUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

public class StringCollectionUtil_retainMatching_1_SBDTest {

    @Test
    public void testRetainMatching() {
        // Arrange: a mutable collection with several strings
        List<String> values = new ArrayList<>(Arrays.asList(
                "apple",   // matches both patterns
                "banana",  // matches the first pattern
                "cherry",  // matches none
                "date"     // matches the second pattern
        ));

        // Patterns: one that matches strings starting with 'a', another that matches strings ending with 'e'
        String[] patterns = new String[] { "^a.*", ".*e$" };

        // Act: invoke the method under test
        StringCollectionUtil.retainMatching(values, patterns);

        // Assert: only the matching elements remain, order is preserved
        List<String> expected = Arrays.asList("apple", "banana", "date");
        assertEquals("The collection should contain only the strings matching at least one pattern",
                expected, values);
    }
}
