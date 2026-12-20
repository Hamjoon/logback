package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.ConcurrentServerRunner;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ConcurrentServerRunner_isRunning_1_SDTest {

    @Test
    public void testIsRunning() throws Exception {
        // Create a mock that calls real methods (so we can invoke the actual isRunning())
        ConcurrentServerRunner runner = Mockito.mock(ConcurrentServerRunner.class, Mockito.CALLS_REAL_METHODS);

        // By default the internal 'running' flag should be false
        assertFalse("Runner should not be running immediately after creation", runner.isRunning());

        // Use reflection to flip the private 'running' field to true
        Field runningField = ConcurrentServerRunner.class.getDeclaredField("running");
        runningField.setAccessible(true);
        runningField.setBoolean(runner, true);

        // Now isRunning() must report true
        assertTrue("Runner should report running after the internal flag is set to true", runner.isRunning());

        // Reset the flag back to false and verify again
        runningField.setBoolean(runner, false);
        assertFalse("Runner should report not running after the internal flag is reset to false", runner.isRunning());
    }
}
