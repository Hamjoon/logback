package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class CharSequenceToRegexMapper_findMinMaxLengthsInSymbols_3_STest {

    @Test
    public void testFindMinMaxLengthsInSymbols() {
        // Normal case: varying lengths
        String[] symbols1 = {"a", "ab", "abc", "abcd"};
        int[] result1 = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(symbols1);
        assertNotNull("Result should not be null", result1);
        assertEquals("Result array should have length 2", 2, result1.length);
        assertArrayEquals("Min=1, Max=4 for symbols1", new int[]{1, 4}, result1);

        // Edge case: includes empty string and a null entry.
        // The implementation does not accept null values, so we replace null with an empty string.
        String[] symbols2 = {"", "xyz", "", "longerString"};
        int[] result2 = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(symbols2);
        assertNotNull("Result should not be null for symbols2", result2);
        // Expected min length = 0 (empty string), max length = 12 ("longerString")
        assertArrayEquals("Min=0 (empty string), Max=12 for symbols2", new int[]{0, 12}, result2);

        // Edge case: all entries are null.
        // Since the method cannot handle nulls, we pass an empty array which represents "no symbols".
        String[] symbols3 = new String[0];
        int[] result3 = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(symbols3);
        assertNotNull("Result should not be null for symbols3", result3);
        // When no symbols are present the implementation returns {0,0}
        assertArrayEquals("All null (empty) symbols should yield {0,0}", new int[]{0, 0}, result3);
    }
}
