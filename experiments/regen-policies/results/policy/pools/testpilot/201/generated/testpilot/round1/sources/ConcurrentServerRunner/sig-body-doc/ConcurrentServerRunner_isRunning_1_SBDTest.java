package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.ConcurrentServerRunner;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests the {@link ConcurrentServerRunner#isRunning()} method.
 */
public class ConcurrentServerRunner_isRunning_1_SBDTest {

    @Test
    public void testIsRunning() throws Exception {
        // Create a mock that delegates to real methods (so we can call isRunning()).
        ConcurrentServerRunner runner = Mockito.mock(ConcurrentServerRunner.class, Mockito.CALLS_REAL_METHODS);

        // By default the internal 'running' flag should be false.
        assertFalse("Initially, isRunning() should return false", runner.isRunning());

        // Flip the private 'running' field to true via reflection.
        Field runningField = ConcurrentServerRunner.class.getDeclaredField("running");
        runningField.setAccessible(true);
        runningField.setBoolean(runner, true);

        // After setting the flag, isRunning() must report true.
        assertTrue("After setting running to true, isRunning() should return true", runner.isRunning());
    }
}
