package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class CharSequenceToRegexMapper_findMinMaxLengthsInSymbols_3_STest {

    @Test
    public void testFindMinMaxLengthsInSymbols() {
        // Arrange: a set of symbols with varying lengths (empty strings are ignored by the implementation)
        String[] symbols = new String[] {
                "x",          // length 1
                "ab",         // length 2
                "hello",      // length 5
                "world!",     // length 6
                "logback",    // length 7
                ""            // length 0 (empty string – the method skips empty entries)
        };

        // Act: invoke the method under test
        int[] minMax = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(symbols);

        // Assert: the first element should be the minimum length (1, because empty strings are ignored),
        // the second element should be the maximum length (7)
        assertNotNull("Result should not be null", minMax);
        assertEquals("Result array should contain exactly two elements", 2, minMax.length);
        assertEquals("Minimum length is incorrect", 1, minMax[0]);
        assertEquals("Maximum length is incorrect", 7, minMax[1]);
    }
}
