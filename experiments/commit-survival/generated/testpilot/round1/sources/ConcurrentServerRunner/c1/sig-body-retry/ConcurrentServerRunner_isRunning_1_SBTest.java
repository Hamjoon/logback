package ch.qos.logback.core.net.server;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link ConcurrentServerRunner#isRunning()}.
 */
public class ConcurrentServerRunner_isRunning_1_SBTest {

    @Test
    public void testIsRunning() throws Exception {
        // Create a concrete instance of the abstract class using an anonymous subclass.
        // Only the {@code run()} method is required for instantiation; it can be a no‑op.
        ConcurrentServerRunner runner = new ConcurrentServerRunner() {
            @Override
            public void run() {
                // No operation needed for this test.
            }
        };

        // Use reflection to access the private 'running' field.
        Field runningField = ConcurrentServerRunner.class.getDeclaredField("running");
        runningField.setAccessible(true);

        // Scenario 1: running = true
        runningField.setBoolean(runner, true);
        assertTrue("isRunning() should return true when the internal flag is true",
                runner.isRunning());

        // Scenario 2: running = false
        runningField.setBoolean(runner, false);
        assertFalse("isRunning() should return false when the internal flag is false",
                runner.isRunning());
    }
}
