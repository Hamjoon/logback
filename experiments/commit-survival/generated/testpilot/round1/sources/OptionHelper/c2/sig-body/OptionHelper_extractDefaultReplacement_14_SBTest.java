package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_extractDefaultReplacement_14_SBTest {

    @Test
    public void testExtractDefaultReplacement() {
        // null input should return an array of two nulls
        String[] result = OptionHelper.extractDefaultReplacement(null);
        assertEquals(2, result.length);
        assertNull(result[0]);
        assertNull(result[1]);

        // no default delimiter present
        result = OptionHelper.extractDefaultReplacement("foo");
        assertEquals(2, result.length);
        assertEquals("foo", result[0]);
        assertNull(result[1]);

        // key with default value
        result = OptionHelper.extractDefaultReplacement("foo:-bar");
        assertEquals(2, result.length);
        assertEquals("foo", result[0]);
        assertEquals("bar", result[1]);

        // empty default value after delimiter
        result = OptionHelper.extractDefaultReplacement("foo:-");
        assertEquals(2, result.length);
        assertEquals("foo", result[0]);
        assertEquals("", result[1]);

        // empty key before delimiter
        result = OptionHelper.extractDefaultReplacement(":-bar");
        assertEquals(2, result.length);
        assertEquals("", result[0]);
        assertEquals("bar", result[1]);

        // multiple delimiters – only the first is used for splitting
        result = OptionHelper.extractDefaultReplacement("a:-b:-c");
        assertEquals(2, result.length);
        assertEquals("a", result[0]);
        assertEquals("b:-c", result[1]);
    }
}
