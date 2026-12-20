package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CharSequenceToRegexMapper;
import org.junit.Test;
import static org.junit.Assert.*;

public class CharSequenceToRegexMapper_findMinMaxLengthsInSymbols_3_SBTest {

    @Test
    public void testFindMinMaxLengthsInSymbols() {
        // Normal case: mix of empty and non‑empty strings
        String[] mixed = {"", "a", "abc", "ab", "", "abcd"};
        int[] resultMixed = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(mixed);
        assertArrayEquals("Mixed symbols should yield min=1 and max=4", new int[]{1, 4}, resultMixed);

        // Edge case: all symbols are empty strings – the method should ignore them
        String[] allEmpty = {"", "", ""};
        int[] resultAllEmpty = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(allEmpty);
        assertArrayEquals("All‑empty symbols should yield min=Integer.MAX_VALUE and max=0",
                new int[]{Integer.MAX_VALUE, 0}, resultAllEmpty);
    }
}
