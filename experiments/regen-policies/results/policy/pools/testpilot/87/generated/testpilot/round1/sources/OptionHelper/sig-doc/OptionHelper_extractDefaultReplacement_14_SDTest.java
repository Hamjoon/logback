package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_extractDefaultReplacement_14_SDTest {

    @Test
    public void testExtractDefaultReplacement() {
        // null input
        String[] result = OptionHelper.extractDefaultReplacement(null);
        assertNotNull("Result should not be null", result);
        assertEquals("Result array should have length 2", 2, result.length);
        assertNull("First element should be null for null input", result[0]);
        assertNull("Second element should be null for null input", result[1]);

        // key without default
        result = OptionHelper.extractDefaultReplacement("myKey");
        assertArrayEquals("Key without default should return key and null",
                new String[] { "myKey", null }, result);

        // key with default value
        result = OptionHelper.extractDefaultReplacement("myKey:defaultValue");
        assertArrayEquals("Key with default should split correctly",
                new String[] { "myKey", "defaultValue" }, result);

        // key with empty default (trailing colon)
        result = OptionHelper.extractDefaultReplacement("myKey:");
        assertArrayEquals("Trailing colon should produce empty default string",
                new String[] { "myKey", "" }, result);

        // empty key with default (leading colon)
        result = OptionHelper.extractDefaultReplacement(":default");
        assertArrayEquals("Leading colon should produce empty key string",
                new String[] { "", "default" }, result);
    }
}
