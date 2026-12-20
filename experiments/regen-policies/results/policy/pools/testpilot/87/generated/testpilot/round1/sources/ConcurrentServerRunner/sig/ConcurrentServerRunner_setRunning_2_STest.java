package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.ConcurrentServerRunner;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the protected {@code setRunning(boolean)} method of {@link ConcurrentServerRunner}.
 */
public class ConcurrentServerRunner_setRunning_2_STest {

    @Test
    public void testSetRunning() throws Exception {
        // Create a concrete instance of ConcurrentServerRunner (it is not abstract).
        ConcurrentServerRunner runner = new ConcurrentServerRunner() {
            // No additional behaviour needed for this test.
        };

        // Access the protected 'running' field via reflection.
        Field runningField = ConcurrentServerRunner.class.getDeclaredField("running");
        runningField.setAccessible(true);

        // Initially the runner should not be running.
        assertFalse("Runner should start as not running", (Boolean) runningField.get(runner));

        // Set to true and verify.
        runner.setRunning(true);
        assertTrue("Runner should be running after setRunning(true)", (Boolean) runningField.get(runner));

        // Set to false and verify.
        runner.setRunning(false);
        assertFalse("Runner should not be running after setRunning(false)", (Boolean) runningField.get(runner));
    }
}
