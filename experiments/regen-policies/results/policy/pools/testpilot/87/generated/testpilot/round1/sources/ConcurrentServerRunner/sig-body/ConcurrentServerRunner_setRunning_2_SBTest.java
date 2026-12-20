package ch.qos.logback.core.net.server;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests the protected {@code setRunning(boolean)} method of {@link ConcurrentServerRunner}.
 * The test uses reflection to invoke the method and to read the {@code running} field.
 */
public class ConcurrentServerRunner_setRunning_2_SBTest {

    @Test
    public void testSetRunning() throws Exception {
        // Create a minimal concrete instance of ConcurrentServerRunner.
        // If the class is abstract, we provide an empty implementation of any abstract methods.
        ConcurrentServerRunner runner = new ConcurrentServerRunner() {
            @Override
            public void run() {
                // No‑op for testing purposes.
            }
        };

        // Obtain the protected setRunning method via reflection.
        Method setRunningMethod = ConcurrentServerRunner.class.getDeclaredMethod("setRunning", boolean.class);
        setRunningMethod.setAccessible(true);

        // Obtain the running field (the state we want to verify).
        Field runningField = ConcurrentServerRunner.class.getDeclaredField("running");
        runningField.setAccessible(true);

        // 1. Set running to true and verify.
        setRunningMethod.invoke(runner, true);
        boolean runningTrue = (Boolean) runningField.get(runner);
        assertTrue("Running should be true after setRunning(true)", runningTrue);

        // 2. Set running to false and verify.
        setRunningMethod.invoke(runner, false);
        boolean runningFalse = (Boolean) runningField.get(runner);
        assertFalse("Running should be false after setRunning(false)", runningFalse);
    }
}
