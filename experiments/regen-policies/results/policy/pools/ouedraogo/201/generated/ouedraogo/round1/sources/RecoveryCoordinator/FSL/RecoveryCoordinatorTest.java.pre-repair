package ch.qos.logback.core.recovery;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Comprehensive JUnit4 test suite for {@link RecoveryCoordinator}.
 *
 * The tests verify:
 * <ul>
 *   <li>Correct initialisation of the back‑off interval.</li>
 *   <li>The {@code isTooSoon()} logic (true when the next allowed time has not been reached,
 *       false when it has and the internal state is updated).</li>
 *   <li>Growth of the back‑off coefficient by the defined multiplier until the maximum
 *       is reached and that it never exceeds the maximum.</li>
 *   <li>The effect of {@code setCurrentTime(long)} on subsequent calls.</li>
 * </ul>
 */
public class RecoveryCoordinatorTest {

    /** Utility to read a private long field via reflection. */
    private static long getPrivateLongField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.getLong(target);
    }

    /** Utility to write a private long field via reflection (used only for sanity checks). */
    @SuppressWarnings("unused")
    private static void setPrivateLongField(Object target, String fieldName, long value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.setLong(target, value);
    }

    /**
     * Verify that the constructor that receives an explicit current time
     * sets {@code next} to {@code currentTime + BACKOFF_COEFFICIENT_MIN}.
     */
    @Test
    public void testConstructorInitialisesNextCorrectly() throws Exception {
        long start = 12345L;
        RecoveryCoordinator rc = new RecoveryCoordinator(start);

        long expectedNext = start + RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN;
        long actualNext = getPrivateLongField(rc, "next");
        assertEquals("next should be start + BACKOFF_COEFFICIENT_MIN", expectedNext, actualNext);
    }

    /**
     * Basic behaviour of {@code isTooSoon()}:
     * <ul>
     *   <li>Immediately after construction it must return {@code true}
     *       because the current time is still before {@code next}.</li>
     *   <li>When the forced time is moved past {@code next} it must return {@code false}
     *       and update {@code next} using the current back‑off coefficient.</li>
     *   <li>A subsequent call with the same time again returns {@code true}.</li>
     * </ul>
     */
    @Test
    public void testIsTooSoonBasicLogic() throws Exception {
        long start = 1000L;
        RecoveryCoordinator rc = new RecoveryCoordinator(start);

        // 1. Immediately – should be too soon (true)
        assertTrue("Immediately after construction should be too soon", rc.isTooSoon());

        // 2. Advance time just beyond the initially computed 'next'
        long initialNext = getPrivateLongField(rc, "next"); // should be start + 20
        long forcedTime = initialNext + 1; // 1 ms after the allowed moment
        rc.setCurrentTime(forcedTime);

        // 3. Now isTooSoon must return false and update 'next'
        assertFalse("After advancing past 'next' should NOT be too soon", rc.isTooSoon());

        // Capture the back‑off coefficient that was used for this update
        long usedCoefficient = RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN; // 20
        long expectedNewNext = forcedTime + usedCoefficient;
        long actualNewNext = getPrivateLongField(rc, "next");
        assertEquals("next must be updated to forcedTime + used back‑off coefficient", expectedNewNext, actualNewNext);

        // 4. With the same forced time the call must be true again (still too soon)
        assertTrue("Calling again without moving time forward should be too soon", rc.isTooSoon());
    }

    /**
     * Verify that the back‑off coefficient grows by the multiplier
     * on each successful “too soon” pass until the configured maximum
     * is reached, and that it never exceeds that maximum.
     */
    @Test
    public void testBackoffCoefficientGrowthAndMaximum() throws Exception {
        RecoveryCoordinator rc = new RecoveryCoordinator(0L);

        long expectedCoefficient = RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN; // 20

        // Loop until we hit the maximum coefficient
        while (expectedCoefficient < RecoveryCoordinator.BACKOFF_COEFFICIENT_MAX) {
            long currentNext = getPrivateLongField(rc, "next");
            long forcedTime = currentNext + 1; // ensure now > next
            rc.setCurrentTime(forcedTime);

            // isTooSoon must return false (allowed to proceed)
            assertFalse("When forced time passes next, isTooSoon should be false", rc.isTooSoon());

            // The new 'next' must be forcedTime + the coefficient that was just used
            long newNext = getPrivateLongField(rc, "next");
            assertEquals("next should be forcedTime + the coefficient used for this pass",
                    forcedTime + expectedCoefficient, newNext);

            // Verify internal backOffCoefficient has been multiplied (or capped)
            long internalCoeff = getPrivateLongField(rc, "backOffCoefficient");
            long expectedNextCoeff = Math.min(expectedCoefficient * RecoveryCoordinator.BACKOFF_MULTIPLIER,
                    RecoveryCoordinator.BACKOFF_COEFFICIENT_MAX);
            assertEquals("backOffCoefficient should be multiplied by the multiplier (or capped)",
                    expectedNextCoeff, internalCoeff);

            // Prepare for next iteration
            expectedCoefficient = expectedNextCoeff;
        }

        // At this point the internal coefficient must be exactly the maximum
        long finalCoeff = getPrivateLongField(rc, "backOffCoefficient");
        assertEquals("Coefficient must have reached the defined maximum",
                RecoveryCoordinator.BACKOFF_COEFFICIENT_MAX, finalCoeff);

        // One more iteration: ensure it stays at MAX and does not overflow
        long lastNext = getPrivateLongField(rc, "next");
        long forcedTime = lastNext + 1;
        rc.setCurrentTime(forcedTime);
        assertFalse("After reaching max, further passes must still return false", rc.isTooSoon());

        long newNext = getPrivateLongField(rc, "next");
        assertEquals("next should be forcedTime + MAX coefficient",
                forcedTime + RecoveryCoordinator.BACKOFF_COEFFICIENT_MAX, newNext);

        long coeffAfter = getPrivateLongField(rc, "backOffCoefficient");
        assertEquals("Coefficient must remain at MAX after additional passes",
                RecoveryCoordinator.BACKOFF_COEFFICIENT_MAX, coeffAfter);
    }

    /**
     * Demonstrate that {@code setCurrentTime} influences the time used by
     * {@code isTooSoon()} irrespective of the value that was supplied to the
     * constructor.
     */
    @Test
    public void testSetCurrentTimeOverridesTime() throws Exception {
        // Use the default constructor (system time) – we cannot control the system clock,
        // but we can override it immediately.
        RecoveryCoordinator rc = new RecoveryCoordinator();

        // Force a time far in the future to guarantee that the next check will be false.
        long forcedFuture = System.currentTimeMillis() + 10_000L;
        rc.setCurrentTime(forcedFuture);

        // Because forcedFuture is well beyond the initially computed 'next',
        // isTooSoon must return false.
        assertFalse("After setting a far‑future current time, isTooSoon must be false", rc.isTooSoon());

        // Verify that the internal 'next' was updated using the current back‑off coefficient.
        long usedCoeff = RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN; // first coefficient used by constructor
        long expectedNext = forcedFuture + usedCoeff;
        long actualNext = getPrivateLongField(rc, "next");
        assertEquals("next should be updated to forcedFuture + used coefficient", expectedNext, actualNext);
    }
}
