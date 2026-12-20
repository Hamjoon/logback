package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.ConcurrentServerRunner;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Tests the {@code isRunning()} method of {@link ConcurrentServerRunner}.
 * The test manipulates the internal {@code running} flag via reflection
 * and verifies that {@code isRunning()} reflects the current state.
 */
public class ConcurrentServerRunner_isRunning_1_SBTest {

    @Test
    public void testIsRunning() throws Exception {
        // Create a mock that calls real methods (so we can invoke isRunning())
        ConcurrentServerRunner runner = Mockito.mock(ConcurrentServerRunner.class, Mockito.CALLS_REAL_METHODS);

        // Access the private 'running' field
        Field runningField = ConcurrentServerRunner.class.getDeclaredField("running");
        runningField.setAccessible(true);

        // Set running = true and verify isRunning() returns true
        runningField.setBoolean(runner, true);
        assertTrue("isRunning() should return true when the internal flag is true", runner.isRunning());

        // Set running = false and verify isRunning() returns false
        runningField.setBoolean(runner, false);
        assertFalse("isRunning() should return false when the internal flag is false", runner.isRunning());
    }
}
