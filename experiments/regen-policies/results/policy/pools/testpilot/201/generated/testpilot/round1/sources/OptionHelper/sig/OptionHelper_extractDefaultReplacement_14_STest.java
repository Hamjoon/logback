package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_extractDefaultReplacement_14_STest {

    @Test
    public void testExtractDefaultReplacement() {
        // case 1: null input should return null
        assertNull(OptionHelper.extractDefaultReplacement(null));

        // case 2: key without a default replacement
        String[] noDefault = OptionHelper.extractDefaultReplacement("myKey");
        assertNotNull(noDefault);
        assertEquals(2, noDefault.length);
        assertEquals("myKey", noDefault[0]);
        assertNull(noDefault[1]);

        // case 3: key with a non‑empty default replacement
        String[] withDefault = OptionHelper.extractDefaultReplacement("myKey:-defaultValue");
        assertArrayEquals(new String[] { "myKey", "defaultValue" }, withDefault);

        // case 4: key with an empty default replacement
        String[] emptyDefault = OptionHelper.extractDefaultReplacement("myKey:-");
        assertArrayEquals(new String[] { "myKey", "" }, emptyDefault);
    }
}
