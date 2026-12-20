package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.ConcurrentServerRunner;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests the protected {@code setRunning(boolean)} method of {@link ConcurrentServerRunner}.
 * The test uses reflection to invoke the method and to read the internal {@code running}
 * flag, verifying that the flag is correctly updated for both {@code true} and {@code false}
 * values.
 */
public class ConcurrentServerRunner_setRunning_2_SBTest {

    @Test
    public void testSetRunning() throws Exception {
        // Create a real instance of ConcurrentServerRunner using a CALLS_REAL_METHODS mock.
        // This avoids having to instantiate any abstract subclasses while still executing
        // the actual code of the class.
        ConcurrentServerRunner runner = Mockito.mock(ConcurrentServerRunner.class, Mockito.CALLS_REAL_METHODS);

        // Obtain the protected setRunning method via reflection.
        Method setRunningMethod = ConcurrentServerRunner.class.getDeclaredMethod("setRunning", boolean.class);
        setRunningMethod.setAccessible(true);

        // Obtain the private/protected 'running' field via reflection.
        Field runningField = ConcurrentServerRunner.class.getDeclaredField("running");
        runningField.setAccessible(true);

        // First, set running to true and verify.
        setRunningMethod.invoke(runner, true);
        boolean runningValue = (Boolean) runningField.get(runner);
        assertTrue("Running flag should be true after setRunning(true)", runningValue);

        // Then, set running to false and verify.
        setRunningMethod.invoke(runner, false);
        runningValue = (Boolean) runningField.get(runner);
        assertFalse("Running flag should be false after setRunning(false)", runningValue);
    }
}
