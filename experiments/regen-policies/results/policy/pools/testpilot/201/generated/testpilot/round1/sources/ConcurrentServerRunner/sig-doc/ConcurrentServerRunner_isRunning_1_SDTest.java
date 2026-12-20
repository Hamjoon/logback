package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.ConcurrentServerRunner;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ConcurrentServerRunner_isRunning_1_SDTest {

    @Test
    public void testIsRunning() throws Exception {
        // Create a concrete instance (ConcurrentServerRunner is not abstract in the current Logback version)
        ConcurrentServerRunner runner = new ConcurrentServerRunner() {
            // No additional behaviour required for this test
        };

        // 1. By default the runner must not be running
        assertFalse("Runner should not be running initially", runner.isRunning());

        // 2. Force the internal 'running' flag to true via reflection and verify the public view
        Field runningField = ConcurrentServerRunner.class.getDeclaredField("running");
        runningField.setAccessible(true);
        runningField.setBoolean(runner, true);
        assertTrue("Runner should report running after the flag is set to true", runner.isRunning());

        // 3. Reset the flag to false and verify again
        runningField.setBoolean(runner, false);
        assertFalse("Runner should report not running after the flag is set to false", runner.isRunning());
    }
}
