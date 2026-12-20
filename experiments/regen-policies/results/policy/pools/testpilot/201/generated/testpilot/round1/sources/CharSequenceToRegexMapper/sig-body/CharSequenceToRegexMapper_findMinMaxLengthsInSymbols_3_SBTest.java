package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CharSequenceToRegexMapper;
import org.junit.Test;
import static org.junit.Assert.*;

public class CharSequenceToRegexMapper_findMinMaxLengthsInSymbols_3_SBTest {

    @Test
    public void testFindMinMaxLengthsInSymbols() {
        // Normal case: mix of empty and non‑empty strings
        String[] symbols = {"", "a", "ab", "abc", ""};
        int[] result = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(symbols);
        assertArrayEquals(new int[]{1, 3}, result);

        // Edge case: all strings are empty – the method should return the sentinel values
        String[] allEmpty = {"", ""};
        int[] resultAllEmpty = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(allEmpty);
        assertArrayEquals(new int[]{Integer.MAX_VALUE, 0}, resultAllEmpty);
    }
}
