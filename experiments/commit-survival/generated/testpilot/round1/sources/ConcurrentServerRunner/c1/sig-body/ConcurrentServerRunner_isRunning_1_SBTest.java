package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.ConcurrentServerRunner;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link ConcurrentServerRunner#isRunning()}.
 */
public class ConcurrentServerRunner_isRunning_1_SBTest {

    @Test
    public void testIsRunning() throws Exception {
        // Create an instance of the class under test
        ConcurrentServerRunner runner = new ConcurrentServerRunner();

        // Use reflection to access the private 'running' field
        Field runningField = ConcurrentServerRunner.class.getDeclaredField("running");
        runningField.setAccessible(true);

        // Scenario 1: running = true
        runningField.setBoolean(runner, true);
        assertTrue("isRunning() should return true when the internal flag is true", runner.isRunning());

        // Scenario 2: running = false
        runningField.setBoolean(runner, false);
        assertFalse("isRunning() should return false when the internal flag is false", runner.isRunning());
    }
}
