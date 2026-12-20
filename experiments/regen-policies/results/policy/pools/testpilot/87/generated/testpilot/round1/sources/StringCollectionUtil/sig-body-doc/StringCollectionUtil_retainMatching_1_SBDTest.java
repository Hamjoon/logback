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

public class StringCollectionUtil_retainMatching_1_SBDTest {

    @Test
    public void testRetainMatching() {
        // Arrange: a collection with a mix of strings
        List<String> values = new ArrayList<>(Arrays.asList(
                "apple", "banana", "apricot", "cherry", "blueberry", "avocado"
        ));

        // Patterns: strings that start with 'a' OR end with 'berry'
        String[] patterns = {"^a.*", ".*berry$"};

        // Act: invoke the method under test
        StringCollectionUtil.retainMatching(values, patterns);

        // Assert: only the matching elements remain, preserving original order
        List<String> expected = Arrays.asList("apple", "apricot", "blueberry", "avocado");
        assertThat("The collection should retain only elements matching the patterns",
                values, Matchers.contains(expected.toArray()));
        assertEquals("Size should match expected number of retained elements",
                expected.size(), values.size());
    }
}
