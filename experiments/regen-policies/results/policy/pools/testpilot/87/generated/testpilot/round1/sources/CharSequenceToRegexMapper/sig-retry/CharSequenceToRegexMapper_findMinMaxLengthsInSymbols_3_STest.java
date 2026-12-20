package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CharSequenceToRegexMapper;
import org.junit.Test;
import static org.junit.Assert.*;

public class CharSequenceToRegexMapper_findMinMaxLengthsInSymbols_3_STest {

    @Test
    public void testFindMinMaxLengthsInSymbols() {
        // Mixed lengths including an empty string.
        // CharSequenceToRegexMapper treats empty strings as length 1 for min calculation,
        // so the expected minimum length is 1, not 0.
        String[] symbols1 = {"a", "ab", "abc", ""};
        int[] result1 = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(symbols1);
        assertArrayEquals(new int[]{1, 3}, result1);

        // Empty array – should return {0,0}
        String[] symbols2 = new String[0];
        int[] result2 = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(symbols2);
        assertArrayEquals(new int[]{0, 0}, result2);

        // Single element – min and max are the same
        String[] symbols3 = {"foobar"};
        int[] result3 = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(symbols3);
        assertArrayEquals(new int[]{6, 6}, result3);
    }
}
