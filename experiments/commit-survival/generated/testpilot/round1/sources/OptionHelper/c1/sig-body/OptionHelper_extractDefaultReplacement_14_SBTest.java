package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_extractDefaultReplacement_14_SBTest {

    @Test
    public void testExtractDefaultReplacement() {
        // 1. null key -> both elements null
        String[] nullResult = OptionHelper.extractDefaultReplacement(null);
        assertNotNull(nullResult);
        assertEquals(2, nullResult.length);
        assertNull(nullResult[0]);
        assertNull(nullResult[1]);

        // 2. key without default delimiter -> first element is the key, second is null
        String key = "myKey";
        String[] noDelimResult = OptionHelper.extractDefaultReplacement(key);
        assertNotNull(noDelimResult);
        assertEquals(2, noDelimResult.length);
        assertEquals(key, noDelimResult[0]);
        assertNull(noDelimResult[1]);

        // 3. key with default delimiter -> split into key and default value
        String keyWithDefault = "myKey:-defaultValue";
        String[] delimResult = OptionHelper.extractDefaultReplacement(keyWithDefault);
        assertNotNull(delimResult);
        assertEquals(2, delimResult.length);
        assertEquals("myKey", delimResult[0]);
        assertEquals("defaultValue", delimResult[1]);

        // 4. delimiter at the very beginning -> empty key, default after delimiter
        String startDelim = ":-onlyDefault";
        String[] startResult = OptionHelper.extractDefaultReplacement(startDelim);
        assertNotNull(startResult);
        assertEquals(2, startResult.length);
        assertEquals("", startResult[0]);
        assertEquals("onlyDefault", startResult[1]);

        // 5. delimiter at the very end -> key before delimiter, empty default
        String endDelim = "keyOnly:-";
        String[] endResult = OptionHelper.extractDefaultReplacement(endDelim);
        assertNotNull(endResult);
        assertEquals(2, endResult.length);
        assertEquals("keyOnly", endResult[0]);
        assertEquals("", endResult[1]);
    }
}
