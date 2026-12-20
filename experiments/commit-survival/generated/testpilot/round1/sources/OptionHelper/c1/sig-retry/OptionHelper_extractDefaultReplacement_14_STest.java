package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_extractDefaultReplacement_14_STest {

    @Test
    public void testExtractDefaultReplacement() {
        // case 1: null input should return a 2‑element array with both entries null
        String[] nullResult = OptionHelper.extractDefaultReplacement(null);
        assertNotNull("Result should not be null for a null input", nullResult);
        assertEquals("Result array should have length 2", 2, nullResult.length);
        assertNull("First element should be null", nullResult[0]);
        assertNull("Second element should be null", nullResult[1]);

        // case 2: key without default replacement
        String[] noDefault = OptionHelper.extractDefaultReplacement("myKey");
        assertNotNull(noDefault);
        assertEquals(2, noDefault.length);
        assertEquals("myKey", noDefault[0]);
        assertNull(noDefault[1]);

        // case 3: key with default replacement using ':-' syntax
        String[] withDefault = OptionHelper.extractDefaultReplacement("myKey:-defaultValue");
        assertNotNull(withDefault);
        assertEquals(2, withDefault.length);
        assertEquals("myKey", withDefault[0]);
        assertEquals("defaultValue", withDefault[1]);

        // case 4: key where default part is empty (e.g., "myKey:-")
        String[] emptyDefault = OptionHelper.extractDefaultReplacement("myKey:-");
        assertNotNull(emptyDefault);
        assertEquals(2, emptyDefault.length);
        assertEquals("myKey", emptyDefault[0]);
        assertEquals("", emptyDefault[1]);
    }
}
