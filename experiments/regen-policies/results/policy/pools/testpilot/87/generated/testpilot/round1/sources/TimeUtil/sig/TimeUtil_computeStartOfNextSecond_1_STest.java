package ch.qos.logback.core.util;

import ch.qos.logback.core.util.TimeUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link TimeUtil#computeStartOfNextSecond(long)}.
 */
public class TimeUtil_computeStartOfNextSecond_1_STest {

    @Test
    public void testComputeStartOfNextSecond() {
        // 1. Exact second boundary – the result should be the next second (now + 1000 ms)
        long exactBoundary = 1_600_000_000_000L; // an arbitrary epoch millisecond that is on a second boundary
        long expectedFromBoundary = exactBoundary + 1_000L;
        assertEquals("When the input is exactly on a second boundary the next second should be returned",
                expectedFromBoundary,
                TimeUtil.computeStartOfNextSecond(exactBoundary));

        // 2. Milliseconds inside a second – the result should round up to the next second start
        long insideSecond = exactBoundary + 123L; // 123 ms after the boundary
        long expectedFromInside = exactBoundary + 1_000L;
        assertEquals("When the input is inside a second the method should round up to the next second start",
                expectedFromInside,
                TimeUtil.computeStartOfNextSecond(insideSecond));

        // 3. A random timestamp – compute the expected value using the same arithmetic as the implementation
        long randomNow = 987_654_321L;
        long expectedRandom = ((randomNow / 1_000L) + 1) * 1_000L;
        assertThat("Random timestamp should be rounded up to the next whole second",
                TimeUtil.computeStartOfNextSecond(randomNow),
                Matchers.equalTo(expectedRandom));
    }
}
