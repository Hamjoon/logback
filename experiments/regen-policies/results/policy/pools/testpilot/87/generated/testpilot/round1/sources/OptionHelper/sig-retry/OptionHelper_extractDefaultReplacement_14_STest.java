package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_extractDefaultReplacement_14_STest {

    @Test
    public void testExtractDefaultReplacement() {
        // null input should yield either null or an empty array (implementation dependent)
        String[] nullResult = OptionHelper.extractDefaultReplacement(null);
        assertTrue("Result should be null or an empty array",
                nullResult == null || nullResult.length == 0);

        // key without a colon should return the key and a null default
        String[] result1 = OptionHelper.extractDefaultReplacement("myKey");
        assertNotNull(result1);
        assertEquals(2, result1.length);
        assertEquals("myKey", result1[0]);
        assertNull(result1[1]);

        // key with a colon should split into key and default value
        String[] result2 = OptionHelper.extractDefaultReplacement("myKey:myDefault");
        assertNotNull(result2);
        assertEquals(2, result2.length);
        assertEquals("myKey", result2[0]);
        assertEquals("myDefault", result2[1]);

        // key with empty default (trailing colon) should give empty string as default
        String[] result3 = OptionHelper.extractDefaultReplacement("myKey:");
        assertNotNull(result3);
        assertEquals(2, result3.length);
        assertEquals("myKey", result3[0]);
        assertEquals("", result3[1]);

        // key with empty actual key (leading colon) should give empty string as key
        String[] result4 = OptionHelper.extractDefaultReplacement(":defaultOnly");
        assertNotNull(result4);
        assertEquals(2, result4.length);
        assertEquals("", result4[0]);
        assertEquals("defaultOnly", result4[1]);
    }
}
