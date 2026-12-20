package ch.qos.logback.core.recovery;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.lang.reflect.Field;

/**
 * Comprehensive JUnit‑4 test suite for {@link RecoveryCoordinator}.
 *
 * <p>This suite follows the prescribed workflow:
 * <ol>
 *   <li>List all public methods (including constructors).</li>
 *   <li>Provide a basic test for each public method.</li>
 *   <li>Identify edge‑cases and exception‑handling scenarios.</li>
 *   <li>Write tests that target those edge‑cases.</li>
 *   <li>Combine everything into a single test class.</li>
 * </ol>
 *
 * The class under test has no public setters or getters for its internal state,
 * therefore the tests use the package‑private {@code setCurrentTime} method and
 * Java reflection to inspect the private {@code backOffCoefficient} field.
 */
public class RecoveryCoordinatorTest {

    // -------------------------------------------------------------------------
    // 1. List of public members (including constructors)
    // -------------------------------------------------------------------------
    // public RecoveryCoordinator()
    // public RecoveryCoordinator(long currentTime)
    // public boolean isTooSoon()

    // -------------------------------------------------------------------------
    // 2. Basic tests for each public method
    // -------------------------------------------------------------------------

    /** Default constructor should initialise {@code next} to {@code now + BACKOFF_COEFFICIENT_MIN}. */
    @Test
    public void testDefaultConstructorInitialisesNext() {
        RecoveryCoordinator rc = new RecoveryCoordinator();
        // At construction time, {@code next} is set to currentTime + backoffCoefficient.
        // Since we cannot read {@code next} directly, we verify the behaviour via isTooSoon().
        // Immediately after construction, the current time (system time) is <= next,
        // therefore isTooSoon() must return true.
        assertTrue("Immediately after default construction isTooSoon() should be true", rc.isTooSoon());
    }

    /** Constructor with explicit current time must respect the supplied time. */
    @Test
    public void testConstructorWithCurrentTime() {
        long forcedNow = 1_000L;
        RecoveryCoordinator rc = new RecoveryCoordinator(forcedNow);
        // With the forced time, next = forcedNow + BACKOFF_COEFFICIENT_MIN.
        // Calling isTooSoon() without moving time forward should still be true.
        assertTrue("With forced current time, isTooSoon() should be true initially", rc.isTooSoon());
    }

    /** Basic behaviour of {@code isTooSoon()} when time has not advanced. */
    @Test
    public void testIsTooSoonReturnsTrueWhenNowBeforeNext() {
        RecoveryCoordinator rc = new RecoveryCoordinator();
        // No time advancement → should be too soon.
        assertTrue(rc.isTooSoon());
    }

    // -------------------------------------------------------------------------
    // 3. Edge‑case identification
    // -------------------------------------------------------------------------
    // * When current time advances beyond {@code next}, isTooSoon() must return false
    //   and recompute {@code next} using the *current* back‑off coefficient.
    // * Back‑off coefficient grows exponentially (×4) until it reaches
    //   BACKOFF_COEFFICIENT_MAX. After reaching the max it must stop growing.
    // * setCurrentTime(long) allows us to force the clock; we must verify that
    //   the forced time is used by both isTooSoon() and the internal back‑off logic.
    // * Repeated calls that keep time ahead of {@code next} should keep increasing
    //   the coefficient (until the max) and consequently increase the interval
    //   between allowed retries.

    // -------------------------------------------------------------------------
    // 4. Tests for identified edge‑cases
    // -------------------------------------------------------------------------

    /** After the internal clock moves past {@code next}, isTooSoon() must return false
     *  and schedule the next allowed time correctly. */
    @Test
    public void testIsTooSoonReturnsFalseWhenNowAfterNextAndUpdatesNext() {
        RecoveryCoordinator rc = new RecoveryCoordinator();
        // Force the internal clock to a value far beyond the initial {@code next}.
        rc.setCurrentTime(System.currentTimeMillis() + 10_000L);
        // Now is after next → should be false (not too soon).
        assertFalse("When current time exceeds next, isTooSoon() should be false", rc.isTooSoon());

        // Subsequent call without moving time should be true because next was recomputed.
        assertTrue("Immediately after a false result, next should be in the future", rc.isTooSoon());
    }

    /** Verify that the back‑off coefficient grows exponentially and caps at the defined maximum. */
    @Test
    public void testBackoffCoefficientGrowthAndMaximum() throws Exception {
        RecoveryCoordinator rc = new RecoveryCoordinator();
        // Use reflection to access the private backOffCoefficient field.
        Field coeffField = RecoveryCoordinator.class.getDeclaredField("backOffCoefficient");
        coeffField.setAccessible(true);

        // Helper to read the current coefficient.
        java.util.function.Supplier<Long> getCoeff = () -> {
            try {
                return (Long) coeffField.get(rc);
            } catch (IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        };

        // Initial coefficient is the minimum.
        assertEquals("Initial back‑off coefficient should be the minimum",
                RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN, (long) getCoeff.get());

        // Repeatedly force time far ahead so that isTooSoon() returns false,
        // causing the internal back‑off coefficient to be multiplied.
        long forcedTime = System.currentTimeMillis();
        for (int i = 0; i < 10; i++) {
            forcedTime += 1_000_000L; // jump far ahead
            rc.setCurrentTime(forcedTime);
            rc.isTooSoon(); // should return false and trigger coefficient growth
        }

        // After enough iterations the coefficient must have reached the maximum
        // but never exceed it.
        long finalCoeff = getCoeff.get();
        assertEquals("Back‑off coefficient must stop at the defined maximum",
                RecoveryCoordinator.BACKOFF_COEFFICIENT_MAX, finalCoeff);
        // Ensure that an additional call does not increase it further.
        rc.setCurrentTime(forcedTime + 1_000_000L);
        rc.isTooSoon();
        assertEquals("Coefficient must remain at maximum after further calls",
                RecoveryCoordinator.BACKOFF_COEFFICIENT_MAX, (long) coeffField.get(rc));
    }

    /** Verify that forcing the current time works for both constructors and subsequent calls. */
    @Test
    public void testSetCurrentTimeAffectsBehaviour() {
        long start = 5_000L;
        RecoveryCoordinator rc = new RecoveryCoordinator(start);
        // At construction, next = start + MIN.
        // Force a time that is still before next → still too soon.
        rc.setCurrentTime(start + 10L);
        assertTrue(rc.isTooSoon());

        // Force a time beyond next → should be false.
        rc.setCurrentTime(start + RecoveryCoordinator.BACKOFF_COEFFICIENT_MIN + 1);
        assertFalse(rc.isTooSoon());

        // After false, next is recomputed based on the current back‑off coefficient.
        // Without moving time forward, a subsequent call must be true.
        assertTrue(rc.isTooSoon());
    }

    // -------------------------------------------------------------------------
    // 5. Combined test file – all tests above constitute the complete suite.
    // -------------------------------------------------------------------------
}
