package ch.qos.logback.core.recovery;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Field;

/**
 * Comprehensive JUnit‑4 test suite for {@link RecoveryCoordinator}.
 *
 * The tests cover:
 * <ul>
 *   <li>Construction with and without an explicit initial time.</li>
 *   <li>Correct initialisation of {@code next} based on the back‑off coefficient.</li>
 *   <li>Behaviour of {@link #isTooSoon()} – true when called before the back‑off period,
 *       false after the period and proper update of {@code next}.</li>
 *   <li>Growth of the back‑off coefficient, respecting the defined maximum.</li>
 *   <li>Effect of {@link #setCurrentTime(long)} on time‑dependent logic.</li>
 *   <li>Edge cases such as reaching the maximum coefficient and multiple consecutive calls.</li>
 * </ul>
 *
 * No mocking or subclassing is used – real {@link RecoveryCoordinator} instances are created
 * and internal state is inspected via reflection where necessary.
 */
public class RecoveryCoordinatorTest {

    // -------------------------------------------------------------------------
    // Helper methods to access private fields for verification
    // -------------------------------------------------------------------------

    private static long getPrivateLong(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.getLong(target);
    }

    private static void setPrivateLong(Object target, String fieldName, long value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.setLong(target, value);
    }

    // -------------------------------------------------------------------------
    // 1. Constructor tests
    // -------------------------------------------------------------------------

    @Test
    public void defaultConstructor_initialisesNextCorrectly() throws Exception {
        RecoveryCoordinator rc = new RecoveryCoordinator();

        long now = System.currentTimeMillis();
        long backoff = getPrivateLong(rc, "backOffCoefficient"); // after constructor this should be 80 (20*4)
        // The coefficient used for the first 'next' is the *initial* value 20.
        long expectedNext = now + RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN;

        long actualNext = getPrivateLong(rc, "next");
        // Allow a small delta because a few ms may have elapsed between construction and now.
        assertTrue("next should be now + 20 (±5 ms)", Math.abs(actualNext - expectedNext) <= 5);
        // Verify that the coefficient has been multiplied once (20 → 80)
        assertEquals(RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN * RecoveryCoordinator.BACKOFF_MULTIPLIER,
                     backoff);
    }

    @Test
    public void constructorWithCurrentTime_initialisesNextCorrectly() throws Exception {
        long fixedNow = 1_600_000_000_000L; // an arbitrary epoch millisecond value
        RecoveryCoordinator rc = new RecoveryCoordinator(fixedNow);

        long expectedNext = fixedNow + RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN;
        long actualNext = getPrivateLong(rc, "next");
        assertEquals("next must be initialTime + 20", expectedNext, actualNext);

        // The back‑off coefficient should have been multiplied once.
        long backoff = getPrivateLong(rc, "backOffCoefficient");
        assertEquals(RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN * RecoveryCoordinator.BACKOFF_MULTIPLIER,
                     backoff);
    }

    // -------------------------------------------------------------------------
    // 2. isTooSoon() basic behaviour
    // -------------------------------------------------------------------------

    @Test
    public void isTooSoon_returnsTrueWhenCalledBeforeBackoffExpires() throws Exception {
        long start = 1_600_000_000_000L;
        RecoveryCoordinator rc = new RecoveryCoordinator(start);

        // At the exact construction moment we are still before the back‑off deadline.
        assertTrue("isTooSoon should be true immediately after construction", rc.isTooSoon());

        // Move time forward but stay before the deadline.
        rc.setCurrentTime(start + 10); // 10 ms < 20 ms back‑off
        assertTrue("isTooSoon should stay true while still within back‑off period", rc.isTooSoon());
    }

    @Test
    public void isTooSoon_returnsFalseWhenBackoffHasExpired_andUpdatesNext() throws Exception {
        long start = 1_600_000_000_000L;
        RecoveryCoordinator rc = new RecoveryCoordinator(start);

        // Fast‑forward to just after the first deadline.
        long firstDeadline = start + RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN; // 20 ms later
        rc.setCurrentTime(firstDeadline + 1);
        assertFalse("isTooSoon should be false after the back‑off period", rc.isTooSoon());

        // Verify that 'next' has been recomputed using the *current* coefficient (which is now 80)
        long expectedNext = (firstDeadline + 1) + RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN * RecoveryCoordinator.BACKOFF_MULTIPLIER;
        long actualNext = getPrivateLong(rc, "next");
        assertEquals("next must be updated using the current back‑off coefficient (80)", expectedNext, actualNext);

        // Verify that the coefficient has been multiplied again (80 → 320)
        long backoff = getPrivateLong(rc, "backOffCoefficient");
        assertEquals(RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN * (long)Math.pow(RecoveryCoordinator.BACKOFF_MULTIPLIER, 2),
                     backoff);
    }

    // -------------------------------------------------------------------------
    // 3. Back‑off coefficient growth and capping at MAX
    // -------------------------------------------------------------------------

    @Test
    public void backoffCoefficient_growsExponentiallyUntilMaximum() throws Exception {
        long start = 0L;
        RecoveryCoordinator rc = new RecoveryCoordinator(start);

        // Helper to fast‑forward time beyond each deadline and invoke isTooSoon()
        for (int i = 0; i < 8; i++) { // 8 iterations are enough to hit the max (20 * 4^7)
            long coeffBefore = getPrivateLong(rc, "backOffCoefficient");
            long next = getPrivateLong(rc, "next");
            rc.setCurrentTime(next + 1);
            assertFalse("Iteration " + i + ": isTooSoon must be false after deadline", rc.isTooSoon());
            long coeffAfter = getPrivateLong(rc, "backOffCoefficient");

            // The coefficient should be multiplied unless it has reached the max.
            if (coeffBefore < RecoveryCoordinator.BACKOFF_COEFFICIENT_MAX) {
                assertEquals("Coefficient should multiply by 4 when below max",
                             coeffBefore * RecoveryCoordinator.BACKOFF_MULTIPLIER,
                             coeffAfter);
            } else {
                assertEquals("Coefficient should stay at MAX once reached", 
                             RecoveryCoordinator.BACKOFF_COEFFICIENT_MAX,
                             coeffAfter);
            }
        }

        // Final assertion: coefficient must be exactly the defined maximum.
        long finalCoeff = getPrivateLong(rc, "backOffCoefficient");
        assertEquals("Final back‑off coefficient must equal the defined maximum",
                     RecoveryCoordinator.BACKOFF_COEFFICIENT_MAX,
                     finalCoeff);
    }

    @Test
    public void backoffCoefficient_doesNotExceedMaximumAfterItIsReached() throws Exception {
        long start = 0L;
        RecoveryCoordinator rc = new RecoveryCoordinator(start);

        // Advance time enough times to reach the maximum.
        for (int i = 0; i < 10; i++) {
            long next = getPrivateLong(rc, "next");
            rc.setCurrentTime(next + 1);
            rc.isTooSoon(); // triggers coefficient growth
        }

        long coeff = getPrivateLong(rc, "backOffCoefficient");
        assertEquals("Coefficient must be capped at MAX", RecoveryCoordinator.BACKOFF_COEFFICIENT_MAX, coeff);

        // One more call should keep it at MAX.
        long next = getPrivateLong(rc, "next");
        rc.setCurrentTime(next + 1);
        rc.isTooSoon();
        long coeffAfter = getPrivateLong(rc, "backOffCoefficient");
        assertEquals("Coefficient must remain at MAX after additional calls", RecoveryCoordinator.BACKOFF_COEFFICIENT_MAX, coeffAfter);
    }

    // -------------------------------------------------------------------------
    // 4. Interaction between setCurrentTime and internal time handling
    // -------------------------------------------------------------------------

    @Test
    public void setCurrentTime_affectsIsTooSoonLogic() throws Exception {
        long start = 5_000L;
        RecoveryCoordinator rc = new RecoveryCoordinator(start);

        // Initially we are within the back‑off period.
        assertTrue(rc.isTooSoon());

        // Force time far in the future.
        rc.setCurrentTime(start + 10_000L);
        assertFalse("After forcing a large future time, isTooSoon must be false", rc.isTooSoon());

        // Verify that the internal 'next' has been recomputed based on the new time.
        long newNext = getPrivateLong(rc, "next");
        long expectedNewNext = (start + 10_000L) + RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN * RecoveryCoordinator.BACKOFF_MULTIPLIER;
        assertEquals("next must be updated with the new forced current time", expectedNewNext, newNext);
    }

    // -------------------------------------------------------------------------
    // 5. Edge case: calling isTooSoon repeatedly without advancing time
    // -------------------------------------------------------------------------

    @Test
    public void repeatedIsTooSoonCallsWithoutTimeAdvanceAlwaysReturnTrue() throws Exception {
        long start = 1_600_000_000_000L;
        RecoveryCoordinator rc = new RecoveryCoordinator(start);

        // First call should be true.
        assertTrue(rc.isTooSoon());

        // Subsequent calls without moving time must stay true.
        for (int i = 0; i < 5; i++) {
            assertTrue("Call " + i + " should still be true", rc.isTooSoon());
        }
    }

    // -------------------------------------------------------------------------
    // 6. Verify that BACKOFF_COEFFICIENT_MAX constant matches the documented calculation
    // -------------------------------------------------------------------------

    @Test
    public void maxCoefficientMatchesCalculatedValue() {
        long expected = RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN *
                        (long)Math.pow(RecoveryCoordinator.BACKOFF_MULTIPLIER, 7);
        assertEquals("BACKOFF_COEFFICIENT_MAX should equal MIN * MULTIPLIER^7",
                     expected,
                     RecoveryCoordinator.BACKOFF_COEFFICIENT_MAX);
    }
}
