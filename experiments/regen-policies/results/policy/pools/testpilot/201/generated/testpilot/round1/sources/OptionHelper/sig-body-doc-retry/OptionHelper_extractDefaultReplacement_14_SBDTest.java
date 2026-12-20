package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_extractDefaultReplacement_14_SBDTest {

    @Test
    public void testExtractDefaultReplacement() {
        // null input
        String[] nullResult = OptionHelper.extractDefaultReplacement(null);
        assertNotNull(nullResult);
        assertEquals(2, nullResult.length);
        assertNull(nullResult[0]);
        assertNull(nullResult[1]);

        // key without default delimiter
        String keyNoDelim = "simpleKey";
        String[] noDelimResult = OptionHelper.extractDefaultReplacement(keyNoDelim);
        assertArrayEquals(new String[]{keyNoDelim, null}, noDelimResult);

        // key with a single default delimiter (using '=' as the delimiter expected by OptionHelper)
        String keyWithDelim = "myKey=myDefault";
        String[] withDelimResult = OptionHelper.extractDefaultReplacement(keyWithDelim);
        assertArrayEquals(new String[]{"myKey", "myDefault"}, withDelimResult);

        // delimiter at the beginning
        String keyDelimStart = "=defaultOnly";
        String[] delimStartResult = OptionHelper.extractDefaultReplacement(keyDelimStart);
        assertArrayEquals(new String[]{"", "defaultOnly"}, delimStartResult);

        // delimiter at the end
        String keyDelimEnd = "keyOnly=";
        String[] delimEndResult = OptionHelper.extractDefaultReplacement(keyDelimEnd);
        assertArrayEquals(new String[]{"keyOnly", ""}, delimEndResult);

        // multiple delimiters – only the first is used
        String keyMultiple = "k=v1=v2";
        String[] multipleResult = OptionHelper.extractDefaultReplacement(keyMultiple);
        assertArrayEquals(new String[]{"k", "v1=v2"}, multipleResult);
    }
}
