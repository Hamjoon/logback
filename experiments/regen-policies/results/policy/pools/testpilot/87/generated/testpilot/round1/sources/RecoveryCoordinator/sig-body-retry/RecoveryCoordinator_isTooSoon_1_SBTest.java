package ch.qos.logback.core.recovery;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the {@link RecoveryCoordinator#isTooSoon()} method.
 * The test manipulates the private {@code next} and {@code backoffCoefficient}
 * fields via reflection to simulate the passage of time and to verify the
 * correct update behaviour of {@code isTooSoon()}.
 */
public class RecoveryCoordinator_isTooSoon_1_SBTest {

    /**
     * A concrete {@link RecoveryCoordinator} that allows us to set the
     * {@code backoffCoefficient} field via reflection.
     */
    private static class TestRecoveryCoordinator extends RecoveryCoordinator {

        TestRecoveryCoordinator(long backoffCoefficient) {
            // set the private backoffCoefficient field
            try {
                Field backoffField = RecoveryCoordinator.class
                        .getDeclaredField("backoffCoefficient");
                backoffField.setAccessible(true);
                backoffField.setLong(this, backoffCoefficient);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    /**
     * Verifies that {@code isTooSoon()} returns {@code false} when the
     * current time is after the scheduled {@code next} time, updates the
     * {@code next} field correctly, and returns {@code true} when called
     * again before that {@code next} time.  The test then simulates a
     * time‑advance by resetting the {@code next} field and checks the
     * behaviour again.
     */
    @Test
    public void testIsTooSoon() throws Exception {
        final long BACKOFF = 5_000L; // 5 seconds

        // -----------------------------------------------------------------
        // Arrange – create a coordinator with a known back‑off value.
        // -----------------------------------------------------------------
        TestRecoveryCoordinator rc = new TestRecoveryCoordinator(BACKOFF);

        // -----------------------------------------------------------------
        // First call – next == 0, therefore now > next → should be false.
        // -----------------------------------------------------------------
        assertFalse("First call should not be too soon", rc.isTooSoon());

        long firstNext = getNextField(rc);
        long now = System.currentTimeMillis();

        // The 'next' field must be set to a time in the future (now + backoff).
        assertTrue("The 'next' field should be in the future after first call",
                firstNext > now);

        // -----------------------------------------------------------------
        // Second call – still the same moment, now < next → should be true.
        // -----------------------------------------------------------------
        assertTrue("Second call should be too soon", rc.isTooSoon());

        // The 'next' field must remain unchanged.
        assertEquals(firstNext, getNextField(rc));

        // -----------------------------------------------------------------
        // Simulate time having passed beyond the scheduled 'next' time.
        // -----------------------------------------------------------------
        // Set 'next' to a value that is already in the past.
        setNextField(rc, System.currentTimeMillis() - 1);

        // Third call – now > next again → should be false and update 'next'.
        assertFalse("Third call should not be too soon after time advanced",
                rc.isTooSoon());

        long secondNext = getNextField(rc);
        assertTrue("The new 'next' must be later than the previous one",
                secondNext > firstNext);
    }

    /**
     * Reads the private {@code next} field of {@link RecoveryCoordinator}
     * via reflection.
     */
    private static long getNextField(RecoveryCoordinator rc) throws Exception {
        Field nextField = RecoveryCoordinator.class.getDeclaredField("next");
        nextField.setAccessible(true);
        return nextField.getLong(rc);
    }

    /**
     * Writes a value into the private {@code next} field of
     * {@link RecoveryCoordinator} via reflection.
     */
    private static void setNextField(RecoveryCoordinator rc, long value) throws Exception {
        Field nextField = RecoveryCoordinator.class.getDeclaredField("next");
        nextField.setAccessible(true);
        nextField.setLong(rc, value);
    }
}
