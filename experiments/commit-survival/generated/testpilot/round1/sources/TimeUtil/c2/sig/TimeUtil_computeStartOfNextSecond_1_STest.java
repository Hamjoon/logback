package ch.qos.logback.core.util;

import ch.qos.logback.core.util.TimeUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;

/**
 * Tests for {@link TimeUtil#computeStartOfNextSecond(long)}.
 * The method should return the epoch millisecond value that marks the
 * beginning of the next whole second after the supplied {@code now} value.
 */
public class TimeUtil_computeStartOfNextSecond_1_STest {

    @Test
    public void testComputeStartOfNextSecond() {
        // Exactly on a second boundary: 0 ms -> 1000 ms
        long result = TimeUtil.computeStartOfNextSecond(0L);
        assertThat(result, equalTo(1000L));

        // Just before a second boundary: 999 ms -> 1000 ms
        result = TimeUtil.computeStartOfNextSecond(999L);
        assertThat(result, equalTo(1000L));

        // Mid‑second: 1500 ms -> 2000 ms
        result = TimeUtil.computeStartOfNextSecond(1500L);
        assertThat(result, equalTo(2000L));

        // Exactly on a later second boundary: 12345 ms -> 13000 ms
        result = TimeUtil.computeStartOfNextSecond(12345L);
        assertThat(result, equalTo(13000L));

        // Large timestamp to ensure no overflow for typical values
        long largeNow = 1_600_000_000_123L; // corresponds to some recent date
        long expected = ((largeNow / 1000) + 1) * 1000;
        result = TimeUtil.computeStartOfNextSecond(largeNow);
        assertThat(result, equalTo(expected));
    }
}
