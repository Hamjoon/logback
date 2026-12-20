package ch.qos.logback.core.util;

import ch.qos.logback.core.util.StringCollectionUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class StringCollectionUtil_removeMatching_3_SBDTest {

    @Test
    public void testRemoveMatching() {
        // Prepare a collection with a mix of values
        List<String> values = new ArrayList<>(Arrays.asList(
                "apple",   // matches ^a.*
                "banana",  // does not match any pattern
                "apricot", // matches ^a.*
                "cherry"   // matches .*rry$
        ));

        // Patterns: strings starting with 'a' OR ending with 'rry'
        String[] patterns = {"^a.*", ".*rry$"};

        // Invoke the method under test
        StringCollectionUtil.removeMatching(values, patterns);

        // Expected collection should contain only the non‑matching element
        List<String> expected = Collections.singletonList("banana");

        assertEquals("The collection should contain only the non‑matching element after removal",
                expected, values);
    }
}
