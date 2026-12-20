package ch.qos.logback.core.net.server;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the protected {@code setRunning(boolean)} method of {@link ConcurrentServerRunner}.
 */
public class ConcurrentServerRunner_setRunning_2_STest {

    /**
     * Concrete subclass that exposes {@code setRunning} and provides a way to read the
     * {@code running} flag via reflection.
     */
    private static class TestRunner extends ConcurrentServerRunner {

        // ---------------------------------------------------------------------
        // Minimal implementation required by the abstract superclass
        // ---------------------------------------------------------------------

        /** No‑op implementation of the abstract {@code configureClient} method. */
        @Override
        protected void configureClient(ConcurrentServerRunner.Client client) {
            // nothing to configure for this test
        }

        /** Minimal {@code run} implementation – the test never starts the thread. */
        @Override
        public void run() {
            // no‑op for testing
        }

        // ---------------------------------------------------------------------
        // Helper methods for the test
        // ---------------------------------------------------------------------

        /** Exposes the protected {@code setRunning} method. */
        public void exposeSetRunning(boolean running) {
            setRunning(running);
        }

        /** Reads the private/protected {@code running} field via reflection. */
        public boolean getRunningFlag() {
            try {
                Field f = ConcurrentServerRunner.class.getDeclaredField("running");
                f.setAccessible(true);
                return f.getBoolean(this);
            } catch (Exception e) {
                throw new RuntimeException("Unable to access running flag", e);
            }
        }
    }

    @Test
    public void testSetRunning() {
        TestRunner runner = new TestRunner();

        // Initially the runner should not be marked as running
        assertFalse("Runner should start not running", runner.getRunningFlag());

        // Set to true and verify
        runner.exposeSetRunning(true);
        assertTrue("Runner should be running after setRunning(true)", runner.getRunningFlag());

        // Set back to false and verify
        runner.exposeSetRunning(false);
        assertFalse("Runner should not be running after setRunning(false)", runner.getRunningFlag());
    }
}
