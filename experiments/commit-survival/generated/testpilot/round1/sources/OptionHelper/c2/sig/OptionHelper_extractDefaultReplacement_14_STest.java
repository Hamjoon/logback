package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_extractDefaultReplacement_14_STest {

    @Test
    public void testExtractDefaultReplacement() {
        // null input should return null
        assertNull(OptionHelper.extractDefaultReplacement(null));

        // key without '=' should return the key and null as default
        String[] result = OptionHelper.extractDefaultReplacement("myKey");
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
