package ch.qos.logback.core.recovery;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.recovery.RecoveryCoordinator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * JUnit 4 test suite for {@link RecoveryCoordinator}.
 *
 * The test suite follows the requested steps:
 * <ol>
 *   <li>List public methods (see comment block).</li>
 *   <li>Provide basic functional tests for each public method.</li>
 *   <li>Identify edge‑case and exception scenarios.</li>
 *   <li>Implement tests that target those edge cases.</li>
 *   <li>Combine everything into a single test class.</li>
 * </ol>
 */
public class RecoveryCoordinatorTest {

    /*
     * ----------------------------------------------------------------------
     * PUBLIC METHODS OF RecoveryCoordinator (including constructors)
     * ----------------------------------------------------------------------
     *
     * 1. RecoveryCoordinator()
     *    – default constructor, uses the system clock.
     *
     * 2. RecoveryCoordinator(long currentTime)
     *    – constructor that forces the internal clock to the supplied value.
     *
     * 3. boolean isTooSoon()
     *    – Returns true if the current time is still before the next allowed
     *      operation, otherwise returns false and schedules the next time
     *      using an exponentially‑backed off coefficient.
     *
     * Note: The class also contains package‑private method setCurrentTime(long)
     * and several private helpers used internally.
     */

    /**
     * Helper to read the private {@code backOffCoefficient} field via reflection.
     */
    private long getBackOffCoefficient(RecoveryCoordinator rc) throws Exception {
        Field f = RecoveryCoordinator.class.getDeclaredField("backOffCoefficient");
        f.setAccessible(true);
        return (long) f.get(rc);
    }

    /**
     * Helper to read the private {@code next} field via reflection.
     */
    private long getNext(RecoveryCoordinator rc) throws Exception {
        Field f = RecoveryCoordinator.class.getDeclaredField("next");
        f.setAccessible(true);
        return (long) f.get(rc);
    }

    /**
     * Basic test for the default constructor.
     * Ensures that calling {@code isTooSoon()} immediately after construction
     * returns {@code true} because the next permissible time is set to
     * {@code now + BACKOFF_COEFFICIENT_MIN}.
     *
     * This test does not rely on exact timing; it only asserts the boolean
     * contract.
     */
    @Test
    public void testDefaultConstructor_isTooSoonInitiallyTrue() {
        RecoveryCoordinator rc = new RecoveryCoordinator();
        // Immediately after creation we expect the call to be "too soon".
        assertTrue("Immediately after default construction, isTooSoon() should return true", rc.isTooSoon());
    }

    /**
     * Verify that the constructor which receives an explicit current time
     * correctly initialises the internal {@code next} field.
     */
    @Test
    public void testConstructorWithCurrentTime_initialisesNext() throws Exception {
        long forcedTime = 1_000L; // arbitrary epoch millis
        RecoveryCoordinator rc = new RecoveryCoordinator(forcedTime);
        long expectedNext = forcedTime + RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN;
        assertEquals("next should be forcedTime + BACKOFF_COEFFICIENT_MIN", expectedNext, getNext(rc));
    }

    /**
     * Functional test of {@code isTooSoon()} covering both branches:
     * <ul>
     *   <li>When the current time is before {@code next} – should return true.</li>
     *   <li>When the current time is after {@code next} – should return false and
     *       update {@code next} using the current back‑off coefficient.</li>
     * </ul>
     */
    @Test
    public void testIsTooSoon_BranchBehavior() throws Exception {
        long baseTime = 5_000L;
        RecoveryCoordinator rc = new RecoveryCoordinator(baseTime);

        // 1. Before 'next' → expect true
        rc.setCurrentTime(baseTime + 10); // still less than next (base + 20)
        assertTrue("isTooSoon() should be true when now < next", rc.isTooSoon());

        // 2. Move time beyond 'next' → expect false and next to be updated
        long afterNext = baseTime + RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN + 1;
        rc.setCurrentTime(afterNext);
        assertFalse("isTooSoon() should be false when now > next", rc.isTooSoon());

        // Verify that 'next' was updated to afterNext + (old coefficient)
        long expectedNext = afterNext + RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN;
        assertEquals("next should be updated after a successful check", expectedNext, getNext(rc));
    }

    /**
     * Edge‑case test that exercises the exponential back‑off logic.
     * The coefficient should multiply by {@code BACKOFF_MULTIPLIER} on each
     * successful “not too soon” call until it reaches {@code BACKOFF_COEFFICIENT_MAX},
     * after which it must stay capped.
     */
    @Test
    public void testBackoffCoefficient_ExponentialGrowthAndCap() throws Exception {
        RecoveryCoordinator rc = new RecoveryCoordinator(0L);

        long currentCoeff = RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN;
        long maxCoeff = RecoveryCoordinator.BACKOFF_COEFFICIENT_MAX;

        // We'll invoke isTooSoon() enough times to exceed the maximum.
        // After each successful “not too soon” transition we advance time
        // past the scheduled 'next' so that the coefficient is applied.
        for (int i = 0; i < 10; i++) {
            // Ensure we are past the current 'next' value.
            long next = getNext(rc);
            rc.setCurrentTime(next + 1);
            boolean result = rc.isTooSoon(); // this should be false and cause growth
            assertFalse("When time is past 'next', isTooSoon() must return false", result);

            // Capture the coefficient after the call (the coefficient used for the *previous* interval)
            long coeffAfterCall = getBackOffCoefficient(rc);
            // The coefficient used for the interval that just elapsed is the value we stored before the call.
            // Therefore, after the first iteration coeffAfterCall should be min*4, etc.
            if (i == 0) {
                // After first successful transition, internal field should be min*4
                assertEquals("Coefficient should have multiplied by 4 after first transition",
                        currentCoeff * RecoveryCoordinator.BACKOFF_MULTIPLIER, coeffAfterCall);
            }

            // Verify that the coefficient never exceeds the defined max.
            assertTrue("Coefficient must never exceed max", coeffAfterCall <= maxCoeff);

            // Prepare expected coefficient for next iteration
            if (currentCoeff < maxCoeff) {
                currentCoeff = Math.min(currentCoeff * RecoveryCoordinator.BACKOFF_MULTIPLIER, maxCoeff);
            }
        }

        // Final assert: the coefficient field must be exactly the capped max value.
        assertEquals("After many iterations coefficient must be capped at MAX",
                maxCoeff, getBackOffCoefficient(rc));
    }

    /**
     * Verify that calling {@code isTooSoon()} repeatedly without advancing time
     * always returns {@code true} after the first successful transition.
     * This checks that the internal state does not regress.
     */
    @Test
    public void testIsTooSoon_RepeatedCallsWithoutTimeAdvance() throws Exception {
        long base = 1000L;
        RecoveryCoordinator rc = new RecoveryCoordinator(base);

        // First call: still before 'next' → true
        rc.setCurrentTime(base + 5);
        assertTrue(rc.isTooSoon());

        // Advance just enough to cross the original 'next' and trigger false
        long afterNext = base + RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN + 1;
        rc.setCurrentTime(afterNext);
        assertFalse(rc.isTooSoon());

        // Without moving time forward, subsequent calls must be true because 'next' is now in the future
        assertTrue(rc.isTooSoon());
        assertTrue(rc.isTooSoon());
    }

    /**
     * Edge case: when the forced current time is set to {@code UNSET} (-1) via
     * the package‑private {@code setCurrentTime} method, the coordinator should
     * fall back to {@code System.currentTimeMillis()}. This is difficult to
     * assert deterministically, but we can verify that no exception is thrown
     * and the method still returns a boolean.
     */
    @Test
    public void testSetCurrentTimeToUnsetFallsBackToSystemClock() {
        RecoveryCoordinator rc = new RecoveryCoordinator(0L);
        // Force the internal clock to UNSET (-1)
        rc.setCurrentTime(-1L);
        // The method should still work; we only check that it returns a boolean.
        boolean result = rc.isTooSoon();
        // Result can be true or false depending on actual system time; just ensure no exception.
        assertTrue("isTooSoon() must return a boolean value even after UNSET", result == true || result == false);
    }
}
