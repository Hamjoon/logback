package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SimpleInvocationGateTest {

    /* --------------------------------------------------------------
     *  Public API extraction (for reference)
     * --------------------------------------------------------------
     * Constructors
     *   SimpleInvocationGate()
     *   SimpleInvocationGate(Duration anIncrement)
     *
     * Static fields
     *   public static final Duration DEFAULT_INCREMENT
     *
     * Methods
     *   boolean isTooSoon(long currentTime)
     * -------------------------------------------------------------- */

    /*** 1. Basic construction tests ***/

    @Test
    public void testDefaultConstructorUsesDefaultIncrement() {
        SimpleInvocationGate gate = new SimpleInvocationGate();
        // The default increment is 60 seconds = 60000 ms
        assertEquals(Duration.buildBySeconds(60).getMilliseconds(),
                     gate.increment.getMilliseconds());
    }

    @Test
    public void testConstructorWithCustomIncrement() {
        Duration inc = Duration.buildBySeconds(10);
        SimpleInvocationGate gate = new SimpleInvocationGate(inc);
        assertEquals(inc.getMilliseconds(), gate.increment.getMilliseconds());
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullDurationThrowsNPE() {
        new SimpleInvocationGate(null);
    }

    /*** 2. Basic isTooSoon behavior ***/

    @Test
    public void testIsTooSoonReturnsFalseWhenCurrentTimeIsMinusOne() {
        SimpleInvocationGate gate = new SimpleInvocationGate();
        assertFalse(gate.isTooSoon(-1L));
    }

    @Test
    public void testFirstCallIsNotTooSoonAndUpdatesNext() {
        SimpleInvocationGate gate = new SimpleInvocationGate();
        long now = System.currentTimeMillis();

        // First call: should be allowed (false)
        assertFalse(gate.isTooSoon(now));

        // Second call with same timestamp: should be too soon (true)
        assertTrue(gate.isTooSoon(now));
    }

    @Test
    public void testIsTooSoonBecomesFalseAfterIncrementElapsed() throws InterruptedException {
        Duration shortInc = Duration.buildByMilliseconds(50);
        SimpleInvocationGate gate = new SimpleInvocationGate(shortInc);
        long now = System.currentTimeMillis();

        // First invocation allowed
        assertFalse(gate.isTooSoon(now));

        // Immediate second call should be too soon
        assertTrue(gate.isTooSoon(now));

        // Wait longer than the increment
        Thread.sleep(60);

        // After the increment period, a new call should be allowed again
        long later = System.currentTimeMillis();
        assertFalse(gate.isTooSoon(later));
    }

    /*** 3. Edge case: zero increment ***/

    @Test
    public void testZeroIncrementNeverBlocks() {
        Duration zeroInc = Duration.buildByMilliseconds(0);
        SimpleInvocationGate gate = new SimpleInvocationGate(zeroInc);
        long now = 123456L;

        // First call
        assertFalse(gate.isTooSoon(now));

        // Even with the same timestamp the gate should allow the call again
        assertFalse(gate.isTooSoon(now));
    }

    /*** 4. Edge case: negative increment ***/

    @Test
    public void testNegativeIncrementBehavesConsistently() {
        Duration negativeInc = Duration.buildBySeconds(-5); // -5000 ms
        SimpleInvocationGate gate = new SimpleInvocationGate(negativeInc);
        long now = 1000L;

        // First call: currentTime >= next (next starts at 0) → allowed
        assertFalse(gate.isTooSoon(now));

        // Because increment is negative, next becomes now-5000.
        // Any later time (now+1) will be >= next, so the gate will keep allowing calls.
        assertFalse(gate.isTooSoon(now + 1));
    }

    /*** 5. Edge case: overflow handling ***/

    @Test
    public void testOverflowDoesNotCauseException() {
        // Use a very large currentTime close to Long.MAX_VALUE
        long nearMax = Long.MAX_VALUE - 10;
        Duration largeInc = Duration.buildByMilliseconds(20);
        SimpleInvocationGate gate = new SimpleInvocationGate(largeInc);

        // First call should be allowed
        assertFalse(gate.isTooSoon(nearMax));

        // The internal next will overflow to a negative value.
        // According to the implementation, any subsequent call with a positive
        // currentTime will be considered "too soon" because currentTime < overflowed next.
        assertTrue(gate.isTooSoon(nearMax + 1));
    }

    /*** 6. Concurrency sanity check (single‑threaded simulation) ***/

    @Test
    public void testSequentialCallsMimicCompareAndSetLogic() {
        SimpleInvocationGate gate = new SimpleInvocationGate(Duration.buildByMilliseconds(30));
        long t1 = 1000L;
        long t2 = 1010L; // still within increment
        long t3 = 1035L; // after increment

        // t1 allowed
        assertFalse(gate.isTooSoon(t1));

        // t2 should be too soon
        assertTrue(gate.isTooSoon(t2));

        // t3 after the 30ms window should be allowed again
        assertFalse(gate.isTooSoon(t3));
    }
}
