package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SimpleInvocationGateTest {

    /**
     * Verify the special case where the supplied time is -1.
     * The method must always return {@code false} and must not modify the gate state.
     */
    @Test
    public void testIsTooSoonWithMinusOne() {
        SimpleInvocationGate gate = new SimpleInvocationGate();
        assertFalse("isTooSoon(-1) must be false", gate.isTooSoon(-1L));

        // a second call with a normal timestamp should behave as if the gate had never been used
        assertFalse("first normal call after -1 must be false", gate.isTooSoon(0L));
    }

    /**
     * Verify the default increment (60 seconds) behavior:
     * <ul>
     *   <li>first call with a timestamp ≥ 0 returns false (not too soon)</li>
     *   <li>subsequent call with the same timestamp returns true (too soon)</li>
     *   <li>call with a timestamp that is exactly the next allowed moment returns false again</li>
     *   <li>any call before the next allowed moment returns true</li>
     * </ul>
     */
    @Test
    public void testDefaultIncrementLogic() {
        SimpleInvocationGate gate = new SimpleInvocationGate(); // uses DEFAULT_INCREMENT = 60 sec
        long incrementMs = SimpleInvocationGate.DEFAULT_INCREMENT.getMilliseconds();

        // 1. first invocation at t = 0
        assertFalse("first call at t=0 should not be too soon", gate.isTooSoon(0L));

        // 2. same timestamp again -> too soon
        assertTrue("second call at same t should be too soon", gate.isTooSoon(0L));

        // 3. just before the next allowed moment (t = incrementMs - 1) -> too soon
        assertTrue("call just before next window should be too soon",
                gate.isTooSoon(incrementMs - 1));

        // 4. exactly at the next allowed moment -> not too soon, gate moves forward
        assertFalse("call at next window start should not be too soon",
                gate.isTooSoon(incrementMs));

        // 5. immediately after that (t = incrementMs + 1) -> too soon again
        assertTrue("call right after window start should be too soon",
                gate.isTooSoon(incrementMs + 1));
    }

    /**
     * Verify that a custom increment works exactly like the default one.
     * Uses a 10‑second increment.
     */
    @Test
    public void testCustomIncrementLogic() {
        Duration tenSeconds = Duration.buildBySeconds(10);
        SimpleInvocationGate gate = new SimpleInvocationGate(tenSeconds);
        long inc = tenSeconds.getMilliseconds();

        long base = 123_456L; // arbitrary start time

        // first call → not too soon
        assertFalse(gate.isTooSoon(base));

        // same timestamp again → too soon
        assertTrue(gate.isTooSoon(base));

        // just before the next allowed moment → too soon
        assertTrue(gate.isTooSoon(base + inc - 1));

        // at the exact next allowed moment → not too soon
        assertFalse(gate.isTooSoon(base + inc));

        // after the window has moved forward, a call inside the new window → too soon
        assertTrue(gate.isTooSoon(base + inc + 1));
    }

    /**
     * When the increment is zero the gate should never block.
     * The implementation will keep resetting {@code atomicNext} to the same value,
     * therefore {@code compareAndSet} always succeeds and {@code isTooSoon} returns {@code false}.
     */
    @Test
    public void testZeroIncrementNeverBlocks() {
        Duration zero = Duration.buildByMilliseconds(0);
        SimpleInvocationGate gate = new SimpleInvocationGate(zero);

        for (int i = 0; i < 5; i++) {
            long now = i * 1000L; // any arbitrary timestamp
            assertFalse("with zero increment, call " + i + " should never be too soon", gate.isTooSoon(now));
        }
    }

    /**
     * Any negative time value other than {@code -1} is treated as a normal timestamp.
     * Because the internal {@code atomicNext} starts at {@code 0},
     * a negative value is always less than {@code next} and therefore considered "too soon".
     */
    @Test
    public void testNegativeTimeOtherThanMinusOne() {
        SimpleInvocationGate gate = new SimpleInvocationGate();

        long negative = -5L;
        assertTrue("negative time other than -1 should be considered too soon", gate.isTooSoon(negative));

        // after a successful positive call, a negative value is still too soon
        gate.isTooSoon(0L); // first successful call, moves the window forward
        assertTrue("negative time remains too soon after window moved", gate.isTooSoon(negative));
    }

    /**
     * Verify that the gate correctly handles a very large increment (e.g., several days).
     * This ensures that the arithmetic does not overflow for typical long values.
     */
    @Test
    public void testLargeIncrement() {
        Duration days = Duration.buildByDays(2); // 2 days ≈ 172 800 000 ms
        SimpleInvocationGate gate = new SimpleInvocationGate(days);
        long inc = days.getMilliseconds();

        long start = 1_000_000L;
        assertFalse(gate.isTooSoon(start));          // first call → ok
        assertTrue(gate.isTooSoon(start));           // same timestamp → too soon
        assertTrue(gate.isTooSoon(start + inc - 1));// just before next window → too soon
        assertFalse(gate.isTooSoon(start + inc));    // exactly at next window → ok
    }
}
