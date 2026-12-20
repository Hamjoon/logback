package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link DefaultInvocationGate#getMask()}.
 *
 * The original test attempted to use a non‑existent single‑argument constructor.
 * {@link DefaultInvocationGate} only provides a no‑arg constructor and a
 * three‑argument constructor {@code DefaultInvocationGate(long period, long offset,
 * long mask)}.  This fixed test uses the three‑argument constructor, supplying an
 * explicit mask value and then verifies that {@code getMask()} returns exactly
 * that value.
 */
public class DefaultInvocationGate_getMask_2_STest {

    @Test
    public void testGetMask_normalPeriod() {
        // Choose an arbitrary period and a corresponding mask.
        long period = 7L;
        long offset = 0L;               // offset is not relevant for this test
        long expectedMask = 0b111L;     // mask = 7 (binary 111)

        DefaultInvocationGate gate = new DefaultInvocationGate(period, offset, expectedMask);

        assertEquals(
                "Mask should match the value supplied to the constructor for period = " + period,
                expectedMask,
                gate.getMask()
        );
    }

    @Test
    public void testGetMask_zeroPeriod() {
        // Edge case: period = 0 should result in a mask of 0.
        long period = 0L;
        long offset = 0L;
        long expectedMask = 0L;

        DefaultInvocationGate gate = new DefaultInvocationGate(period, offset, expectedMask);

        assertEquals(
                "Mask should be 0 when period is 0",
                expectedMask,
                gate.getMask()
        );
    }
}
