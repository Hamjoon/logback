package ch.qos.logback.core.net.server;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.net.Socket;

/**
 * Test for {@link ConcurrentServerRunner#isRunning()}.
 *
 * <p>The original test tried to instantiate {@code ConcurrentServerRunner} directly,
 * but the class is abstract.  Here we create an anonymous concrete subclass that
 * provides a minimal implementation of the only abstract method {@code process(Socket)}.
 * This allows us to instantiate the runner and verify the behaviour of the
 * {@code isRunning()} accessor.</p>
 */
public class ConcurrentServerRunner_isRunning_1_SBTest {

    @Test
    public void testIsRunning() throws Exception {
        // Create a concrete instance of the abstract class via an anonymous subclass
        ConcurrentServerRunner runner = new ConcurrentServerRunner() {
            @Override
            protected void process(Socket socket) {
                // No‑op implementation – the test does not need real socket handling
            }
        };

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
