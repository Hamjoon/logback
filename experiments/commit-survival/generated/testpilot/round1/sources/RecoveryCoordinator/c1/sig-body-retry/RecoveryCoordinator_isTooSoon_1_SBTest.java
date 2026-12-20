package ch.qos.logback.core.recovery;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link RecoveryCoordinator#isTooSoon()}.
 * The test verifies both the “too soon” (true) and “not too soon” (false) paths,
 * and also checks that the internal {@code next} field is updated correctly.
 *
 * This version does not rely on overriding non‑existent methods; instead it
 * manipulates the private state of {@link RecoveryCoordinator} via reflection
 * to control the back‑off coefficient and the {@code next} timestamp.
 */
public class RecoveryCoordinator_isTooSoon_1_SBTest {

    /**
     * Utility to set a private field via reflection.
     */
    private static void setPrivateField(Object target, String fieldName, long value) throws Exception {
        Field f = RecoveryCoordinator.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        f.setLong(target, value);
    }

    /**
     * Utility to read a private field via reflection.
     */
    private static long getPrivateField(Object target, String fieldName) throws Exception {
        Field f = RecoveryCoordinator.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.getLong(target);
    }

    @Test
    public void testIsTooSoon() throws Exception {
        // -----------------------------------------------------------------
        // Initialise a fresh coordinator and force a known back‑off value.
        // -----------------------------------------------------------------
        RecoveryCoordinator rc = new RecoveryCoordinator();

        // set backoffCoefficient = 500 (the value used in the original test)
        setPrivateField(rc, "backoffCoefficient", 500L);

        // Ensure the internal 'next' timestamp starts at 0
        setPrivateField(rc, "next", 0L);

        // -----------------------------------------------------------------
        // First call – now > next (0) → should be false
        // and 'next' should become now + backoff (≈ now + 500)
        // -----------------------------------------------------------------
        assertFalse("First call should not be too soon", rc.isTooSoon());

        long nowAfterFirst = System.currentTimeMillis(); // approximate current time
        long nextAfterFirst = getPrivateField(rc, "next");
        long expectedNextLowerBound = nowAfterFirst + 500L - 10L; // allow small timing drift
        long expectedNextUpperBound = nowAfterFirst + 500L + 10L;
        assertTrue(
                "next should be updated to now + backoff (within tolerance)",
                nextAfterFirst >= expectedNextLowerBound && nextAfterFirst <= expectedNextUpperBound
        );

        // -----------------------------------------------------------------
        // Second call – artificially set 'next' to a future value,
        // so now < next → should be true
        // -----------------------------------------------------------------
        long future = System.currentTimeMillis() + 1_000L; // 1 second in the future
        setPrivateField(rc, "next", future);
        assertTrue("Second call should be too soon (now < next)", rc.isTooSoon());

        // -----------------------------------------------------------------
        // Third call – set 'next' to a past value, now > next → should be false
        // and 'next' should be updated again to now + backoff
        // -----------------------------------------------------------------
        long past = System.currentTimeMillis() - 1_000L; // 1 second in the past
        setPrivateField(rc, "next", past);
        assertFalse("Third call should not be too soon (now > next)", rc.isTooSoon());

        long nowAfterThird = System.currentTimeMillis();
        long nextAfterThird = getPrivateField(rc, "next");
        long expectedThirdLower = nowAfterThird + 500L - 10L;
        long expectedThirdUpper = nowAfterThird + 500L + 10L;
        assertTrue(
                "next should be updated to new now + backoff (within tolerance)",
                nextAfterThird >= expectedThirdLower && nextAfterThird <= expectedThirdUpper
        );
    }
}
