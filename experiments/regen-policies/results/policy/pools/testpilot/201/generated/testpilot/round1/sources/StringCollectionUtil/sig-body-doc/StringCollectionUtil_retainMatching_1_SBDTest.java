package ch.qos.logback.core.util;

import ch.qos.logback.core.util.StringCollectionUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link StringCollectionUtil#retainMatching(java.util.Collection, String[])}.
 */
public class StringCollectionUtil_retainMatching_1_SBDTest {

    @Test
    public void testRetainMatching() {
        // Arrange: a collection with a mix of strings
        List<String> values = new ArrayList<>(Arrays.asList(
                "apple",   // matches "^a.*"
                "banana",  // matches none
                "apricot", // matches "^a.*"
                "cherry",  // matches ".*rry$"
                "date"     // matches none
        ));

        // Act: retain only those strings that match at least one of the patterns
        String[] patterns = {"^a.*", ".*rry$"};
        StringCollectionUtil.retainMatching(values, patterns);

        // Assert: the collection should contain only the matching elements,
        // preserving the original order of the retained items.
        List<String> expected = Arrays.asList("apple", "apricot", "cherry");
        assertEquals("The collection should contain only the strings matching the given patterns",
                expected, values);
    }
}
