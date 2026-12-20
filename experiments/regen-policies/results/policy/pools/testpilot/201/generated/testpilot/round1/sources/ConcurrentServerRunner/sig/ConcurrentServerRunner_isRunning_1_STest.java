package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.ConcurrentServerRunner;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests for {@link ConcurrentServerRunner#isRunning()}.
 */
public class ConcurrentServerRunner_isRunning_1_STest {

    @Test
    public void testIsRunning() throws Exception {
        // Create a mock that calls real methods (so isRunning() executes the actual code)
        ConcurrentServerRunner runner = Mockito.mock(ConcurrentServerRunner.class, Mockito.CALLS_REAL_METHODS);

        // Access the private 'running' field via reflection
        Field runningField = ConcurrentServerRunner.class.getDeclaredField("running");
        runningField.setAccessible(true);

        // When the flag is true, isRunning() must return true
        runningField.set(runner, true);
        assertTrue("isRunning() should return true when the internal flag is true", runner.isRunning());

        // When the flag is false, isRunning() must return false
        runningField.set(runner, false);
        assertFalse("isRunning() should return false when the internal flag is false", runner.isRunning());
    }
}
