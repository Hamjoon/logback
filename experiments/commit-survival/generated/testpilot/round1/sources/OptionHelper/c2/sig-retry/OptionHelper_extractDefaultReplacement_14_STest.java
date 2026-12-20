package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_extractDefaultReplacement_14_STest {

    @Test
    public void testExtractDefaultReplacement() {
        // null input should return an empty array (as per current OptionHelper implementation)
        String[] result = OptionHelper.extractDefaultReplacement(null);
        assertNotNull("Result should not be null", result);
        assertEquals("Result array should be empty for null input", 0, result.length);
        // alternatively you could use:
        // assertArrayEquals(new String[0], result);

        // key without '=' should return the key and null as default
        result = OptionHelper.extractDefaultReplacement("myKey");
        assertArrayEquals(new String[] { "myKey", null }, result);

        // key with a default value
        result = OptionHelper.extractDefaultReplacement("myKey=defaultValue");
        assertArrayEquals(new String[] { "myKey", "defaultValue" }, result);

        // key with an empty default value (trailing '=')
        result = OptionHelper.extractDefaultReplacement("myKey=");
        assertArrayEquals(new String[] { "myKey", "" }, result);

        // key with an empty name (leading '=')
        result = OptionHelper.extractDefaultReplacement("=default");
        assertArrayEquals(new String[] { "", "default" }, result);
    }
}
