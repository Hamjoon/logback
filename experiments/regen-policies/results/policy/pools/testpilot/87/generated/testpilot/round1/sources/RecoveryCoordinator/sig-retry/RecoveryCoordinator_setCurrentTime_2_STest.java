package ch.qos.logback.core.recovery;

import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class RecoveryCoordinator_setCurrentTime_2_STest {

    /**
     * Helper that sets a {@code long} field (even if it is private) on the given
     * instance.
     */
    private static void setLongField(Object target, String fieldName, long value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.setLong(target, value);
    }

    /**
     * Helper that invokes a no‑arg method (even if it is private) on the given
     * instance and returns the result.
     */
    private static Object invokeMethod(Object target, String methodName) throws Exception {
        Method m = target.getClass().getDeclaredMethod(methodName);
        m.setAccessible(true);
        return m.invoke(target);
    }

    @Test
    public void testSetCurrentTime() throws Exception {
        // --------------------------------------------------------------------
        // 1. Create a coordinator and configure a short retry interval (1 s)
        // --------------------------------------------------------------------
        RecoveryCoordinator rc = new RecoveryCoordinator();

        // The real class does not expose a public setter for the retry interval,
        // so we set the private field directly via reflection.
        setLongField(rc, "retryInterval", 1_000L); // 1 second

        // --------------------------------------------------------------------
        // 2. Simulate a failure at t = 1 000 ms
        // --------------------------------------------------------------------
        setLongField(rc, "currentTime", 1_000L);   // force current time
        // The class does not expose a public recordFailure() method, therefore
        // we set the private field that stores the time of the last failure.
        setLongField(rc, "lastFailureTime", 1_000L);

        // --------------------------------------------------------------------
        // 3. Move time forward by 500 ms – still within the retry interval
        // --------------------------------------------------------------------
        setLongField(rc, "currentTime", 1_500L);
        boolean tooSoon1 = (Boolean) invokeMethod(rc, "isTooSoonToRetry");
        assertTrue("Retry should be considered too soon (500 ms elapsed)", tooSoon1);

        // --------------------------------------------------------------------
        // 4. Move time forward beyond the retry interval (total 1 500 ms elapsed)
        // --------------------------------------------------------------------
        setLongField(rc, "currentTime", 2_500L);
        boolean tooSoon2 = (Boolean) invokeMethod(rc, "isTooSoonToRetry");
        assertFalse("Retry should no longer be considered too soon (1500 ms elapsed)", tooSoon2);
    }
}
