package ch.qos.logback.core.recovery;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Fixed test for {@link RecoveryCoordinator#isTooSoon()}.
 *
 * The original test used non‑existent setter methods. This version
 * manipulates the internal state of {@code RecoveryCoordinator}
 * via reflection, which works regardless of the visibility of the
 * fields in the current Logback version.
 */
public class RecoveryCoordinator_isTooSoon_1_STest {

    /**
     * Helper that sets a {@code long} field on the given object,
     * making the field accessible if necessary.
     */
    private static void setLongField(Object target, String fieldName, long value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.setLong(target, value);
    }

    @Test
    public void testIsTooSoon() throws Exception {
        long now = System.currentTimeMillis();

        // -------------------------------------------------
        // Instance 1 – a recent failure should be "too soon"
        // -------------------------------------------------
        RecoveryCoordinator rc1 = new RecoveryCoordinator();

        // First call always returns false (clears the first‑time flag)
        assertFalse("First call must not be considered too soon", rc1.isTooSoon());

        // Configure the internal state via reflection
        setLongField(rc1, "retryInterval", 1000L);          // 1 second interval
        setLongField(rc1, "lastFailureTime", now - 500L);   // failure 500 ms ago

        // Now the coordinator should deem it "too soon"
        assertTrue(
                "Failure 500 ms ago should be too soon (interval = 1000 ms)",
                rc1.isTooSoon()
        );

        // -------------------------------------------------
        // Instance 2 – a failure that happened long enough ago should NOT be "too soon"
        // -------------------------------------------------
        RecoveryCoordinator rc2 = new RecoveryCoordinator();

        // First call clears the first‑time flag
        assertFalse("First call must not be considered too soon", rc2.isTooSoon());

        // Configure the internal state via reflection
        setLongField(rc2, "retryInterval", 1000L);          // same interval
        setLongField(rc2, "lastFailureTime", now - 1500L);  // failure 1500 ms ago

        // Now the coordinator should consider it NOT "too soon"
        assertFalse(
                "Failure 1500 ms ago should NOT be too soon (interval = 1000 ms)",
                rc2.isTooSoon()
        );
    }
}
