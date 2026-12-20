package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CharSequenceToRegexMapper;
import org.junit.Test;
import static org.junit.Assert.*;

public class CharSequenceToRegexMapper_findMinMaxLengthsInSymbols_3_SBTest {

    @Test
    public void testFindMinMaxLengthsInSymbols() {
        // Scenario 1: mixed lengths with empty strings that should be ignored
        String[] mixed = {"a", "ab", "", "abcde", "abcd", ""};
        int[] mixedResult = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(mixed);
        // Expected min = 1 (\"a\"), max = 5 (\"abcde\")
        assertArrayEquals(new int[]{1, 5}, mixedResult);

        // Scenario 2: all entries are empty strings – they are all ignored
        String[] allEmpty = {"", "", ""};
        int[] emptyResult = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(allEmpty);
        // According to the implementation, min stays Integer.MAX_VALUE and max stays 0
        assertArrayEquals(new int[]{Integer.MAX_VALUE, 0}, emptyResult);
    }
}
