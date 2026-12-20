package ch.qos.logback.core.recovery;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests for {@link RecoveryCoordinator#setCurrentTime(long)}.
 *
 * The original test used public setters that are not present in the
 * {@code RecoveryCoordinator} implementation.  This version manipulates the
 * internal state via reflection so that the test can compile and still verify
 * the behaviour of {@code setCurrentTime} together with {@code isTooSoonToRetry}.
 */
public class RecoveryCoordinator_setCurrentTime_2_STest {

    @Test
    public void testSetCurrentTime() throws Exception {
        // --------------------------------------------------------------------
        // 1. Create a coordinator and configure a short retry interval (1 sec)
        // --------------------------------------------------------------------
        RecoveryCoordinator rc = new RecoveryCoordinator();

        // set retryInterval = 1000 ms
        setPrivateField(rc, "retryInterval", 1000L);

        // --------------------------------------------------------------------
        // 2. Put the coordinator into error state and initialise lastErrorTime
        // --------------------------------------------------------------------
        // errorState = true
        setPrivateField(rc, "errorState", true);
        // choose an arbitrary base time for the last error
        long baseErrorTime = 1_000_000L;
        setPrivateField(rc, "lastErrorTime", baseErrorTime);

        // --------------------------------------------------------------------
        // 3. Force the current time to a point *before* the retry interval
        // --------------------------------------------------------------------
        invokeSetCurrentTime(rc, baseErrorTime + 500L); // 0.5 s later
        assertTrue(
                "Should be too soon to retry when forced time is within the retry interval",
                invokeIsTooSoonToRetry(rc));

        // --------------------------------------------------------------------
        // 4. Force the current time to a point *after* the retry interval
        // --------------------------------------------------------------------
        invokeSetCurrentTime(rc, baseErrorTime + 1_500L); // 1.5 s later
        assertFalse(
                "Should not be too soon to retry when forced time exceeds the retry interval",
                invokeIsTooSoonToRetry(rc));
    }

    // ------------------------------------------------------------------------
    // Reflection helpers
    // ------------------------------------------------------------------------

    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    private static void invokeSetCurrentTime(Object target, long time) throws Exception {
        Method m = target.getClass().getDeclaredMethod("setCurrentTime", long.class);
        m.setAccessible(true);
        m.invoke(target, time);
    }

    private static boolean invokeIsTooSoonToRetry(Object target) throws Exception {
        Method m = target.getClass().getDeclaredMethod("isTooSoonToRetry");
        m.setAccessible(true);
        return (Boolean) m.invoke(target);
    }
}
