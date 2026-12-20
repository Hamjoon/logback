package ch.qos.logback.core.util;

import ch.qos.logback.core.util.TimeUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimeUtil_computeStartOfNextMinute_2_STest {

    @Test
    public void testComputeStartOfNextMinute() {
        // Helper to compute the expected value using the same logic as the method under test.
        java.util.function.LongUnaryOperator expected = now -> ((now / 60000L) + 1L) * 60000L;

        // 1. Arbitrary timestamp
        long now1 = 123_456_789L;
        assertEquals(expected.applyAsLong(now1), TimeUtil.computeStartOfNextMinute(now1));

        // 2. Exactly on a minute boundary (0 ms)
        long now2 = 0L;
        assertEquals(expected.applyAsLong(now2), TimeUtil.computeStartOfNextMinute(now2));

        // 3. Just before a minute boundary
        long now3 = 59_999L;
        assertEquals(expected.applyAsLong(now3), TimeUtil.computeStartOfNextMinute(now3));

        // 4. Exactly on a later minute boundary
        long now4 = 60_000L;
        assertEquals(expected.applyAsLong(now4), TimeUtil.computeStartOfNextMinute(now4));

        // 5. Large timestamp to ensure no overflow issues
        long now5 = 9_223_372_036_854_775_000L; // close to Long.MAX_VALUE but still safe for division
        assertEquals(expected.applyAsLong(now5), TimeUtil.computeStartOfNextMinute(now5));
    }
}
