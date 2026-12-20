package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SimpleInvocationGateTest {

    /* --------------------------------------------------------------------- */
    /* 1. Construction tests                                                   */
    /* --------------------------------------------------------------------- */

    @Test
    public void defaultConstructorUsesDefaultIncrement() {
        SimpleInvocationGate gate = new SimpleInvocationGate();
        // DEFAULT_INCREMENT is 60 seconds → 60_000 ms
        assertEquals(Duration.buildBySeconds(60).getMilliseconds(),
                     gate.increment.getMilliseconds());
    }

    @Test
    public void customIncrementIsStoredCorrectly() {
        Duration custom = Duration.buildByMilliseconds(1234);
        SimpleInvocationGate gate = new SimpleInvocationGate(custom);
        assertEquals(custom.getMilliseconds(), gate.increment.getMilliseconds());
    }

    /* --------------------------------------------------------------------- */
    /* 2. Basic isTooSoon behaviour                                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void firstCallIsNotTooSoon() {
        SimpleInvocationGate gate = new SimpleInvocationGate();
        // currentTime = 0, first call should be allowed → false
        assertFalse(gate.isTooSoon(0L));
    }

    @Test
    public void secondCallImmediatelyIsTooSoon() {
        SimpleInvocationGate gate = new SimpleInvocationGate();
        long now = 0L;
        assertFalse(gate.isTooSoon(now));   // first call → false
        assertTrue(gate.isTooSoon(now));    // second call → true
    }

    @Test
    public void afterIncrementPeriodGateOpensAgain() throws InterruptedException {
        // use a short increment to keep the test fast
        Duration shortInc = Duration.buildByMilliseconds(10);
        SimpleInvocationGate gate = new SimpleInvocationGate(shortInc);

        long now = System.currentTimeMillis();
        assertFalse(gate.isTooSoon(now)); // first call

        // wait longer than the increment
        Thread.sleep(20);

        long later = System.currentTimeMillis();
        assertFalse(gate.isTooSoon(later)); // should be allowed again
    }

    /* --------------------------------------------------------------------- */
    /* 3. Edge‑case tests                                                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void sentinelMinusOneIsNeverTooSoon() {
        SimpleInvocationGate gate = new SimpleInvocationGate();
        // regardless of internal state, -1 must return false
        assertFalse(gate.isTooSoon(-1L));
        // call again to ensure the behaviour is stable
        assertFalse(gate.isTooSoon(-1L));
    }

    @Test
    public void zeroIncrementNeverBlocksAfterFirstCall() {
        Duration zero = Duration.buildByMilliseconds(0);
        SimpleInvocationGate gate = new SimpleInvocationGate(zero);

        long now = 1000L;
        assertFalse(gate.isTooSoon(now)); // first call
        // because increment is 0, next is set to the same value; compareAndSet succeeds
        // subsequent calls should also succeed → false
        assertFalse(gate.isTooSoon(now));
        assertFalse(gate.isTooSoon(now + 1));
    }

    @Test
    public void largeCurrentTimeNearLongMaxDoesNotThrow() {
        Duration inc = Duration.buildByMilliseconds(1);
        SimpleInvocationGate gate = new SimpleInvocationGate(inc);

        long nearMax = Long.MAX_VALUE - 10;
        // first call should be allowed
        assertFalse(gate.isTooSoon(nearMax));
        // second call (same time) should be too soon
        assertTrue(gate.isTooSoon(nearMax));

        // call with a value that overflows when increment is added
        long overflowTime = Long.MAX_VALUE;
        // No exception expected; behaviour follows the same logic
        assertTrue(gate.isTooSoon(overflowTime));
    }
}
