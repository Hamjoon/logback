package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_extractDefaultReplacement_14_SBDTest {

    @Test
    public void testExtractDefaultReplacement() {
        // null input
        String[] result = OptionHelper.extractDefaultReplacement(null);
        assertNull("First element should be null for null input", result[0]);
        assertNull("Second element should be null for null input", result[1]);

        // no default delimiter
        result = OptionHelper.extractDefaultReplacement("foo");
        assertEquals("First element should be the whole key when no delimiter", "foo", result[0]);
        assertNull("Second element should be null when no delimiter", result[1]);

        // key with default value
        result = OptionHelper.extractDefaultReplacement("foo:-bar");
        assertEquals("First element should be the key part before delimiter", "foo", result[0]);
        assertEquals("Second element should be the default value after delimiter", "bar", result[1]);

        // key with empty default value
        result = OptionHelper.extractDefaultReplacement("foo:-");
        assertEquals("First element should be the key part before delimiter", "foo", result[0]);
        assertEquals("Second element should be empty string when default is empty", "", result[1]);

        // empty key with default value
        result = OptionHelper.extractDefaultReplacement(":-bar");
        assertEquals("First element should be empty string when key part is empty", "", result[0]);
        assertEquals("Second element should be the default value after delimiter", "bar", result[1]);
    }
}
