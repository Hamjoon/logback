package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.ConcurrentServerRunner;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class ConcurrentServerRunner_isRunning_1_SBTest {

    @Test
    public void testIsRunning() throws Exception {
        // Create a fresh instance
        ConcurrentServerRunner runner = new ConcurrentServerRunner();

        // By default the runner should not be running
        assertFalse("Initially running should be false", runner.isRunning());

        // Use reflection to manipulate the private 'running' field
        Field runningField = ConcurrentServerRunner.class.getDeclaredField("running");
        runningField.setAccessible(true);

        // Set the field to true and verify isRunning() reflects the change
        runningField.setBoolean(runner, true);
        assertTrue("After setting running to true, isRunning() should return true", runner.isRunning());

        // Set the field back to false and verify again
        runningField.setBoolean(runner, false);
        assertFalse("After setting running to false, isRunning() should return false", runner.isRunning());
    }
}
