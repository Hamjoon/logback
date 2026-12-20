package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CharSequenceToRegexMapper;
import org.junit.Test;
import static org.junit.Assert.*;

public class CharSequenceToRegexMapper_findMinMaxLengthsInSymbols_3_SBTest {

    @Test
    public void testFindMinMaxLengthsInSymbols() {
        // Mixed symbols with empty strings – empty strings should be ignored.
        String[] mixed = {"", "ab", "c", "defg", ""};
        int[] mixedResult = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(mixed);
        assertArrayEquals(new int[]{1, 4}, mixedResult);

        // All symbols are empty – the method should return the sentinel values.
        String[] allEmpty = {"", "", ""};
        int[] emptyResult = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(allEmpty);
        assertArrayEquals(new int[]{Integer.MAX_VALUE, 0}, emptyResult);
    }
}
