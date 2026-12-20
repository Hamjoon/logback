package ch.qos.logback.core.util;

import ch.qos.logback.core.util.StringCollectionUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class StringCollectionUtil_removeMatching_3_SBDTest {

    @Test
    public void testRemoveMatching() {
        // Arrange: a collection containing a mix of values
        List<String> values = new ArrayList<>(Arrays.asList(
                "apple",      // should be removed (starts with 'a')
                "banana",    // should stay
                "apricot",   // should be removed (starts with 'a')
                "cherry",    // should stay
                "blueberry"  // should be removed (ends with 'berry')
        ));

        // Patterns: any string that starts with 'a' OR ends with 'berry'
        String[] patterns = {"^a.*", ".*berry$"};

        // Act: invoke the method under test
        StringCollectionUtil.removeMatching(values, patterns);

        // Assert: only the non‑matching elements remain, in original order
        List<String> expected = Arrays.asList("banana", "cherry");
        assertEquals("The collection should contain only the non‑matching elements", expected, values);
    }
}
