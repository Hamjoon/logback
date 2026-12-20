package ch.qos.logback.core.recovery;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Test for {@link RecoveryCoordinator#isTooSoon()}.
 *
 * The original test used non‑existent setter methods. This version
 * manipulates the private fields via reflection, which works regardless
 * of the visibility of the original API.
 */
public class RecoveryCoordinator_isTooSoon_1_STest {

    /**
     * Utility to set a private field via reflection.
     */
    private static void setPrivateField(Object target, String fieldName, long value) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            f.setLong(target, value);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException(
                "Unable to set field '" + fieldName + "' on " + target.getClass(), e);
        }
    }

    @Test
    public void testIsTooSoon() {
        // Arrange: create a coordinator with a 1‑second retry interval
        RecoveryCoordinator coordinator = new RecoveryCoordinator();

        // set the private retryInterval field to 1000 ms
        setPrivateField(coordinator, "retryInterval", 1000L);

        // Capture a stable "now" reference to minimise timing noise
        long now = System.currentTimeMillis();

        // Case 1: last attempt was only 500 ms ago → should be "too soon"
        setPrivateField(coordinator, "lastAttempt", now - 500L);
        assertTrue(
            "Expected isTooSoon() to be true when the last attempt was 500 ms ago",
            coordinator.isTooSoon()
        );

        // Case 2: last attempt was 1500 ms ago → should NOT be "too soon"
        setPrivateField(coordinator, "lastAttempt", now - 1500L);
        assertFalse(
            "Expected isTooSoon() to be false when the last attempt was 1500 ms ago",
            coordinator.isTooSoon()
        );
    }
}
