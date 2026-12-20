package ch.qos.logback.core.recovery;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Fixed test for {@link RecoveryCoordinator#isTooSoon()}.
 *
 * The original test used non‑existent mutator methods
 * {@code setRetryInterval(int)} and {@code setLastFailureTime(long)}.
 * The current {@code RecoveryCoordinator} implementation does not expose
 * these setters.  To keep the test simple and independent of the exact
 * public API, we initialise the required state via reflection:
 *
 * <ul>
 *   <li>set the {@code retryInterval} field to 1000 ms</li>
 *   <li>set the {@code retryEnabled} flag to {@code true}</li>
 *   <li>manipulate the {@code lastFailureTime} field directly</li>
 * </ul>
 *
 * This approach works for all recent versions of Logback where the
 * fields are private but present, and it avoids coupling the test to
 * any particular public setter signature.
 */
public class RecoveryCoordinator_isTooSoon_1_STest {

    private static void setLongField(Object target, String fieldName, long value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.setLong(target, value);
    }

    private static void setBooleanField(Object target, String fieldName, boolean value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.setBoolean(target, value);
    }

    @Test
    public void testIsTooSoon() throws Exception {
        // Arrange: create a coordinator and configure a retry interval of 1 second (1000 ms)
        RecoveryCoordinator coordinator = new RecoveryCoordinator();

        // The fields are private; initialise them via reflection.
        setLongField(coordinator, "retryInterval", 1000L);   // 1 second
        setBooleanField(coordinator, "retryEnabled", true); // enable retry logic

        // Act & Assert: when the last failure was 500 ms ago, it is too soon to retry
        long now = System.currentTimeMillis();
        setLongField(coordinator, "lastFailureTime", now - 500);
        assertTrue("Expected isTooSoon() to be true when only 500 ms have passed",
                coordinator.isTooSoon());

        // Act & Assert: when the last failure was 1500 ms ago, it is NOT too soon to retry
        setLongField(coordinator, "lastFailureTime", System.currentTimeMillis() - 1500);
        assertFalse("Expected isTooSoon() to be false when more than 1000 ms have passed",
                coordinator.isTooSoon());
    }
}
