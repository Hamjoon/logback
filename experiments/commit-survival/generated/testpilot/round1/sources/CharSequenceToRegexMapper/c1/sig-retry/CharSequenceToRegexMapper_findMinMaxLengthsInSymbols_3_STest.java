package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class CharSequenceToRegexMapper_findMinMaxLengthsInSymbols_3_STest {

    @Test
    public void testFindMinMaxLengthsInSymbols() {
        // 1. All fixed‑length symbols – min and max should be the sum of their lengths.
        // Each symbol must represent a single literal token; therefore we split the
        // original strings into individual characters.
        int[] resultFixed = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(
                new String[] { "a", "b", "c", "d", "e", "f" });
        assertArrayEquals(new int[] { 6, 6 }, resultFixed);

        // 2. Unbounded quantifier (.*) – min is sum of fixed parts, max is Integer.MAX_VALUE.
        int[] resultUnboundedStar = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(
                new String[] { "a", ".*", "b" });
        assertArrayEquals(new int[] { 2, Integer.MAX_VALUE }, resultUnboundedStar);

        // 3. Unbounded quantifier with at least one character (.+) – min includes the mandatory char.
        int[] resultUnboundedPlus = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(
                new String[] { "a", ".+", "b" });
        assertArrayEquals(new int[] { 3, Integer.MAX_VALUE }, resultUnboundedPlus);

        // 4. Bounded repetition ({m,n}) – min and max should reflect the bounds.
        int[] resultBounded = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(
                new String[] { "a", ".{2,5}", "b" });
        assertArrayEquals(new int[] { 4, 7 }, resultBounded);

        // 5. Empty symbol array – both min and max are zero.
        int[] resultEmpty = CharSequenceToRegexMapper.findMinMaxLengthsInSymbols(
                new String[] {});
        assertArrayEquals(new int[] { 0, 0 }, resultEmpty);
    }
}
