package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_extractDefaultReplacement_14_SBTest {

    @Test
    public void testExtractDefaultReplacement() {
        // 1. null input should return a two‑element array with both entries null
        String[] nullResult = OptionHelper.extractDefaultReplacement(null);
        assertNotNull("Result array must not be null", nullResult);
        assertEquals("Result array must have length 2", 2, nullResult.length);
        assertNull("First element should be null for null input", nullResult[0]);
        assertNull("Second element should be null for null input", nullResult[1]);

        // 2. input without the default delimiter should return the original key as first element
        //    and null as second element
        String keyWithoutDelimiter = "simpleKey";
        String[] noDelimResult = OptionHelper.extractDefaultReplacement(keyWithoutDelimiter);
        assertNotNull(noDelimResult);
        assertEquals(2, noDelimResult.length);
        assertEquals("First element must be the original key", keyWithoutDelimiter, noDelimResult[0]);
        assertNull("Second element must be null when delimiter is absent", noDelimResult[1]);

        // 3. input containing the default delimiter (":-") should split correctly
        String keyWithDelimiter = "myKey:-myDefault";
        String[] delimResult = OptionHelper.extractDefaultReplacement(keyWithDelimiter);
        assertNotNull(delimResult);
        assertEquals(2, delimResult.length);
        assertEquals("First element must be the part before the delimiter", "myKey", delimResult[0]);
        assertEquals("Second element must be the part after the delimiter", "myDefault", delimResult[1]);

        // 4. delimiter at the start or end should be handled gracefully
        String leadingDelimiter = ":-onlyDefault";
        String[] leadingResult = OptionHelper.extractDefaultReplacement(leadingDelimiter);
        assertEquals("", leadingResult[0]); // empty string before delimiter
        assertEquals("onlyDefault", leadingResult[1]);

        String trailingDelimiter = "onlyKey:-";
        String[] trailingResult = OptionHelper.extractDefaultReplacement(trailingDelimiter);
        assertEquals("onlyKey", trailingResult[0]);
        assertEquals("", trailingResult[1]); // empty string after delimiter
    }
}
