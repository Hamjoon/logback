package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.ConcurrentServerRunner;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ConcurrentServerRunner_isRunning_1_SBDTest {

    @Test
    public void testIsRunning() throws Exception {
        // Create a mock that calls real methods so we can invoke the actual isRunning()
        ConcurrentServerRunner runner = Mockito.mock(ConcurrentServerRunner.class, Mockito.CALLS_REAL_METHODS);

        // Access the private 'running' field via reflection
        Field runningField = ConcurrentServerRunner.class.getDeclaredField("running");
        runningField.setAccessible(true);

        // Initially the runner should not be running (default boolean value is false)
        assertFalse("Runner should be not running initially", runner.isRunning());

        // Simulate the server being started
        runningField.setBoolean(runner, true);
        assertTrue("Runner should report running after field is set to true", runner.isRunning());

        // Simulate the server being stopped
        runningField.setBoolean(runner, false);
        assertFalse("Runner should report not running after field is set back to false", runner.isRunning());
    }
}
