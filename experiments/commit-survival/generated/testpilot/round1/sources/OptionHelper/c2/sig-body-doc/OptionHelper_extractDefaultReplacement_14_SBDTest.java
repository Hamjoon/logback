package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_extractDefaultReplacement_14_SBDTest {

    @Test
    public void testExtractDefaultReplacement() {
        // 1. null input – both elements should be null
        String[] result = OptionHelper.extractDefaultReplacement(null);
        assertNotNull("Result array must not be null", result);
        assertEquals("Result array must have length 2", 2, result.length);
        assertNull("First element should be null for null input", result[0]);
        assertNull("Second element should be null for null input", result[1]);

        // 2. No default delimiter – second element stays null
        result = OptionHelper.extractDefaultReplacement("myKey");
        assertEquals("myKey", result[0]);
        assertNull("No default value supplied, second element must be null", result[1]);

        // 3. With default delimiter (standard ':-')
        result = OptionHelper.extractDefaultReplacement("myKey:-defaultValue");
        assertEquals("myKey", result[0]);
        assertEquals("defaultValue", result[1]);

        // 4. With default delimiter but empty default value
        result = OptionHelper.extractDefaultReplacement("myKey:-");
        assertEquals("myKey", result[0]);
        assertEquals("", result[1]);

        // 5. Delimiter at the very beginning – key part becomes empty string
        result = OptionHelper.extractDefaultReplacement(":-onlyDefault");
        assertEquals("", result[0]);
        assertEquals("onlyDefault", result[1]);
    }
}
