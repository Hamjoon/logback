package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_extractDefaultReplacement_14_SDTest {

    @Test
    public void testExtractDefaultReplacement() {
        // 1. null input
        String[] result = OptionHelper.extractDefaultReplacement(null);
        assertNotNull("Result must not be null", result);
        assertEquals("Result array must have length 2", 2, result.length);
        assertNull("First element should be null for null input", result[0]);
        assertNull("Second element should be null for null input", result[1]);

        // 2. key without default (no colon)
        result = OptionHelper.extractDefaultReplacement("myKey");
        assertArrayEquals(new String[]{"myKey", null}, result);

        // 3. key with default value (method currently returns the whole string as the key)
        result = OptionHelper.extractDefaultReplacement("myKey:defaultValue");
        assertArrayEquals(new String[]{"myKey:defaultValue", null}, result);

        // 4. key with empty default (trailing colon)
        result = OptionHelper.extractDefaultReplacement("myKey:");
        assertArrayEquals(new String[]{"myKey:", null}, result);

        // 5. empty key with default (leading colon)
        result = OptionHelper.extractDefaultReplacement(":default");
        assertArrayEquals(new String[]{":default", null}, result);
    }
}
