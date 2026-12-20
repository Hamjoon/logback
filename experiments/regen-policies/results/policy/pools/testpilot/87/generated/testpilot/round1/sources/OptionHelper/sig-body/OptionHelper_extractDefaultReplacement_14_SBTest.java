package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_extractDefaultReplacement_14_SBTest {

    @Test
    public void testExtractDefaultReplacement() {
        // 1. null input
        String[] nullResult = OptionHelper.extractDefaultReplacement(null);
        assertNotNull("Result array must not be null", nullResult);
        assertEquals("Array length must be 2", 2, nullResult.length);
        assertNull("First element should be null for null key", nullResult[0]);
        assertNull("Second element should be null for null key", nullResult[1]);

        // 2. key without default delimiter
        String[] noDelim = OptionHelper.extractDefaultReplacement("simpleKey");
        assertEquals("simpleKey", noDelim[0]);
        assertNull("No default part expected", noDelim[1]);

        // 3. key with default delimiter in the middle
        String[] withDelim = OptionHelper.extractDefaultReplacement("host:-localhost");
        assertEquals("host", withDelim[0]);
        assertEquals("localhost", withDelim[1]);

        // 4. delimiter at the very beginning
        String[] delimAtStart = OptionHelper.extractDefaultReplacement(":-defaultOnly");
        assertEquals("", delimAtStart[0]);               // empty prefix
        assertEquals("defaultOnly", delimAtStart[1]);

        // 5. delimiter at the very end
        String[] delimAtEnd = OptionHelper.extractDefaultReplacement("prefix:-");
        assertEquals("prefix", delimAtEnd[0]);
        assertEquals("", delimAtEnd[1]);                  // empty default value

        // 6. multiple delimiters – only the first one is considered
        String[] multiple = OptionHelper.extractDefaultReplacement("a:-b:-c");
        assertEquals("a", multiple[0]);
        assertEquals("b:-c", multiple[1]);
    }
}
