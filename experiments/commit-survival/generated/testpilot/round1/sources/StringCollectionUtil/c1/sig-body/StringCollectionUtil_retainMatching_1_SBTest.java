package ch.qos.logback.core.util;

import ch.qos.logback.core.util.StringCollectionUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class StringCollectionUtil_retainMatching_1_SBTest {

    @Test
    public void testRetainMatching() {
        // Prepare a mutable collection with a mix of values
        List<String> values = new ArrayList<>(Arrays.asList(
                "foo1",   // matches "foo*"
                "foo2",   // matches both "foo*" and "*2"
                "bar1",   // matches none
                "bar2"    // matches "*2"
        ));

        // Apply retainMatching with two patterns:
        //  - "foo*"  : any string that starts with "foo"
        //  - "*2"    : any string that ends with "2"
        StringCollectionUtil.retainMatching(values, "foo*", "*2");

        // After the call only the matching elements should remain
        assertEquals("Unexpected number of retained elements", 3, values.size());
        assertTrue("Expected 'foo1' to be retained", values.contains("foo1"));
        assertTrue("Expected 'foo2' to be retained", values.contains("foo2"));
        assertTrue("Expected 'bar2' to be retained", values.contains("bar2"));
        assertFalse("Did not expect 'bar1' to be retained", values.contains("bar1"));
    }
}
