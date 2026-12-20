package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.ConcurrentServerRunner;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link ConcurrentServerRunner#isRunning()}.
 */
public class ConcurrentServerRunner_isRunning_1_SBDTest {

    @Test
    public void testIsRunning() throws Exception {
        // Create a fresh instance – it should not be running yet.
        ConcurrentServerRunner runner = new ConcurrentServerRunner();
        assertFalse("Initially the runner must not be running", runner.isRunning());

        // Use reflection to manipulate the private 'running' field.
        Field runningField = ConcurrentServerRunner.class.getDeclaredField("running");
        runningField.setAccessible(true);

        // Simulate the runner having been started.
        runningField.setBoolean(runner, true);
        assertTrue("After setting the field to true, isRunning() must return true", runner.isRunning());

        // Simulate the runner having been stopped.
        runningField.setBoolean(runner, false);
        assertFalse("After resetting the field to false, isRunning() must return false", runner.isRunning());
    }
}
