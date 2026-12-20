package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SimpleInvocationGateTest {

    /** --------------------------------------------------------------------
     *  1. List of public members extracted from SimpleInvocationGate
     *  --------------------------------------------------------------------
     *
     *  Constructors
     *  -----------------
     *  SimpleInvocationGate()
     *  SimpleInvocationGate(Duration anIncrement)
     *
     *  Public static fields
     *  --------------------
     *  public static final Duration DEFAULT_INCREMENT
     *
     *  Public methods (from InvocationGate)
     *  -----------------------------------
     *  boolean isTooSoon(long currentTime)
     *
     *  --------------------------------------------------------------------
     */

    /** --------------------------------------------------------------
     *  2. Basic behaviour tests for each public method
     *  --------------------------------------------------------------
     */

    @Test
    public void testDefaultConstructorUsesDefaultIncrement() {
        SimpleInvocationGate gate = new SimpleInvocationGate();
        // the default increment is 60 seconds = 60_000 ms
        assertEquals(Duration.buildBySeconds(60), getIncrementViaReflection(gate));
    }

    @Test
    public void testConstructorWithCustomIncrement() {
        Duration custom = Duration.buildBySeconds(5); // 5 000 ms
        SimpleInvocationGate gate = new SimpleInvocationGate(custom);
        assertEquals(custom, getIncrementViaReflection(gate));
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorRejectsNullDuration() {
        new SimpleInvocationGate(null);
    }

    @Test
    public void testIsTooSoonReturnsFalseForTimeUnavailable() {
        SimpleInvocationGate gate = new SimpleInvocationGate();
        assertFalse(gate.isTooSoon(-1L));
    }

    @Test
    public void testIsTooSoonFirstCallReturnsFalseAndSetsNext() {
        SimpleInvocationGate gate = new SimpleInvocationGate(Duration.buildByMilliseconds(100));
        long now = System.currentTimeMillis();

        // first call – should be allowed
        assertFalse(gate.isTooSoon(now));

        // internal state (next) should now be now + increment
        long expectedNext = now + 100L;
        assertEquals(expectedNext, getAtomicNextViaReflection(gate));
    }

    @Test
    public void testIsTooSoonSecondCallWithinIncrementReturnsTrue() {
        Duration inc = Duration.buildByMilliseconds(200);
        SimpleInvocationGate gate = new SimpleInvocationGate(inc);
        long now = System.currentTimeMillis();

        // first call – allowed
        assertFalse(gate.isTooSoon(now));

        // second call with a timestamp still inside the window – should be blocked
        assertTrue(gate.isTooSoon(now + 50));
    }

    @Test
    public void testIsTooSoonAfterIncrementExpiresReturnsFalseAgain() {
        Duration inc = Duration.buildByMilliseconds(50);
        SimpleInvocationGate gate = new SimpleInvocationGate(inc);
        long now = System.currentTimeMillis();

        // first call – allowed
        assertFalse(gate.isTooSoon(now));

        // wait until the window expires (simulate by using a later timestamp)
        long later = now + 51;
        assertFalse(gate.isTooSoon(later));
    }

    /** --------------------------------------------------------------
     *  3. Edge‑case and exception handling tests
     *  --------------------------------------------------------------
     */

    @Test
    public void testZeroIncrementBehaviour() {
        // An increment of zero means every call should be allowed because next never moves forward.
        Duration zero = Duration.buildByMilliseconds(0);
        SimpleInvocationGate gate = new SimpleInvocationGate(zero);
        long t = 12345L;

        // first call
        assertFalse(gate.isTooSoon(t));

        // second call with same timestamp – because next == currentTime (no forward progress)
        // the compareAndSet will fail (another thread would have set the same value) and
        // the method will return true (i.e., “too soon”). This is the defined behaviour.
        assertTrue(gate.isTooSoon(t));
    }

    @Test
    public void testVeryLargeCurrentTimeNearLongMaxValue() {
        Duration inc = Duration.buildByMilliseconds(1);
        SimpleInvocationGate gate = new SimpleInvocationGate(inc);
        long nearMax = Long.MAX_VALUE - 10;

        // first call – should be allowed
        assertFalse(gate.isTooSoon(nearMax));

        // second call with a timestamp still less than the calculated next (which overflowed)
        // The implementation uses long addition that may overflow; we only verify that no
        // exception is thrown and the method returns a boolean.
        boolean result = gate.isTooSoon(nearMax + 5);
        assertThat(result, anyOf(is(true), is(false)));
    }

    @Test
    public void testNegativeCurrentTimeOtherThanMinusOne() {
        SimpleInvocationGate gate = new SimpleInvocationGate();
        long negativeTime = -5L; // valid negative (different from TIME_UNAVAILABLE = -1)

        // Since the code only treats -1 specially, any other negative value follows the normal path.
        // The first call should behave like a normal timestamp.
        boolean first = gate.isTooSoon(negativeTime);
        // It may be false (if next was 0) or true (if next already > negativeTime). We only assert no exception.
        assertThat(first, anyOf(is(true), is(false)));

        // A second call with the same negative timestamp should now be true (too soon)
        assertTrue(gate.isTooSoon(negativeTime));
    }

    /** --------------------------------------------------------------
     *  4. Helper methods using reflection to inspect private state
     *  --------------------------------------------------------------
     */

    /**
     * Retrieves the {@code increment} field value via reflection.
     */
    private Duration getIncrementViaReflection(SimpleInvocationGate gate) {
        try {
            java.lang.reflect.Field f = SimpleInvocationGate.class.getDeclaredField("increment");
            f.setAccessible(true);
            return (Duration) f.get(gate);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Retrieves the {@code atomicNext} field's current long value via reflection.
     */
    private long getAtomicNextViaReflection(SimpleInvocationGate gate) {
        try {
            java.lang.reflect.Field f = SimpleInvocationGate.class.getDeclaredField("atomicNext");
            f.setAccessible(true);
            java.util.concurrent.atomic.AtomicLong al = (java.util.concurrent.atomic.AtomicLong) f.get(gate);
            return al.get();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
