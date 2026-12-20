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
        // Prepare a mutable collection with several distinct values
        List<String> values = new ArrayList<>(Arrays.asList("one", "two", "three", "four"));

        // Apply retainMatching with patterns that match only a subset of the values
        StringCollectionUtil.retainMatching(values, "two", "four", "non‑existent");

        // Verify that only the matching elements remain
        assertEquals("Only two elements should be retained", 2, values.size());
        assertTrue("The collection should contain \"two\"", values.contains("two"));
        assertTrue("The collection should contain \"four\"", values.contains("four"));
        assertFalse("The collection should not contain \"one\"", values.contains("one"));
        assertFalse("The collection should not contain \"three\"", values.contains("three"));
    }
}
