package ch.qos.logback.core.net.server;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentServerRunner_setRunning_2_STest {

    /**
     * Minimal concrete subclass of {@link ConcurrentServerRunner} that
     * exposes the protected {@code setRunning} method and provides a way
     * to read the {@code running} flag for verification.
     */
    private static class TestRunner extends ConcurrentServerRunner {
        // Required abstract methods – they are not used in this test.

        @Override
        protected void startServer() {
            // no‑op
        }

        @Override
        protected void stopServer() {
            // no‑op
        }

        @Override
        protected void configureClient(Client client) {
            // no‑op – not needed for this test
        }

        // Expose the protected setter as a public method for the test.
        public void setRunningPublic(boolean running) {
            super.setRunning(running);
        }

        // Helper to read the protected 'running' field.
        public boolean isRunningFlag() {
            try {
                java.lang.reflect.Field f = ConcurrentServerRunner.class.getDeclaredField("running");
                f.setAccessible(true);
                return f.getBoolean(this);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    @Test
    public void testSetRunning() {
        TestRunner runner = new TestRunner();

        // By default the runner should not be running.
        assertFalse("Initial running flag should be false", runner.isRunningFlag());

        // Turn it on and verify.
        runner.setRunningPublic(true);
        assertTrue("Running flag should be true after setRunning(true)", runner.isRunningFlag());

        // Turn it off again and verify.
        runner.setRunningPublic(false);
        assertFalse("Running flag should be false after setRunning(false)", runner.isRunningFlag());
    }
}
