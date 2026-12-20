package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CharSequenceToRegexMapper;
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

        // Edge case: includes empty string and null entries
        String[] symbols2 = {"", "xyz", null, "longerString"};
        int[] result2 = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(symbols2);
        assertNotNull(result2);
        assertArrayEquals("Min=0 (empty string), Max=12 for symbols2", new int[]{0, 12}, result2);

        // Edge case: all entries are null
        String[] symbols3 = {null, null};
        int[] result3 = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(symbols3);
        assertNotNull(result3);
        // When no non‑null symbols are present the implementation returns {0,0}
        assertArrayEquals("All null symbols should yield {0,0}", new int[]{0, 0}, result3);
    }
}
