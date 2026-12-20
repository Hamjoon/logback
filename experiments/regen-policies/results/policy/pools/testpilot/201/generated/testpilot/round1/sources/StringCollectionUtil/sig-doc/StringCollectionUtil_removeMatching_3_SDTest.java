package ch.qos.logback.core.util;

import ch.qos.logback.core.util.StringCollectionUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

public class StringCollectionUtil_removeMatching_3_SDTest {

    @Test
    public void testRemoveMatching() {
        // Prepare a mutable collection with a mix of values
        List<String> values = new ArrayList<>(Arrays.asList(
                "apple",    // matches "^a.*"
                "banana",   // does NOT match any pattern
                "apricot",  // matches "^a.*"
                "cherry",   // matches ".*rry$"
                "date"      // does NOT match any pattern
        ));

        // Define patterns: strings starting with 'a' OR ending with 'rry'
        String[] patterns = new String[] { "^a.*", ".*rry$" };

        // Invoke the method under test
        StringCollectionUtil.removeMatching(values, patterns);

        // Expected collection after removal: only the non‑matching entries remain
        List<String> expected = Arrays.asList("banana", "date");

        // Verify size
        assertEquals("Unexpected number of elements after removal", expected.size(), values.size());

        // Verify content (order is preserved by ArrayList)
        assertEquals("Remaining elements differ from expected", expected, values);
    }
}
