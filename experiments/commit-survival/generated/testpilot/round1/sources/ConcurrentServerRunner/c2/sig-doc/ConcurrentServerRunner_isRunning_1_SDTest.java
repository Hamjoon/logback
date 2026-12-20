package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.ConcurrentServerRunner;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ConcurrentServerRunner_isRunning_1_SDTest {

    @Test
    public void testIsRunning() throws Exception {
        // Create a fresh instance – it should not be running initially.
        ConcurrentServerRunner runner = new ConcurrentServerRunner();
        assertFalse("Initially the runner must not be running", runner.isRunning());

        // Use reflection to flip the private 'running' flag to true.
        Field runningField = ConcurrentServerRunner.class.getDeclaredField("running");
        runningField.setAccessible(true);
        runningField.setBoolean(runner, true);

        // Now isRunning() should report true.
        assertTrue("After setting the flag, the runner must report running", runner.isRunning());

        // Reset the flag to false and verify the method reflects the change.
        runningField.setBoolean(runner, false);
        assertFalse("After clearing the flag, the runner must report not running", runner.isRunning());
    }
}
