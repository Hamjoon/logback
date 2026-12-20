package ch.qos.logback.core.net.server;

import org.junit.Test;

import java.lang.reflect.Field;
import java.net.ServerSocketFactory;

import static org.junit.Assert.*;

public class ConcurrentServerRunner_isRunning_1_SDTest {

    /**
     * Minimal concrete implementation of the abstract {@link ConcurrentServerRunner}
     * required for the test. All abstract methods are overridden with no‑op
     * implementations because the test only exercises the {@code isRunning()}
     * method, which depends solely on the private {@code running} flag.
     */
    private static class TestConcurrentServerRunner extends ConcurrentServerRunner {

        @Override
        protected ServerSocketFactory getServerSocketFactory() {
            // No real server socket is needed for this test.
            return null;
        }

        @Override
        protected void startServer() throws Exception {
            // No‑op – not used in this test.
        }

        @Override
        protected void stopServer() throws Exception {
            // No‑op – not used in this test.
        }
    }

    @Test
    public void testIsRunning() throws Exception {
        // Create a fresh instance – it should not be running initially.
        ConcurrentServerRunner runner = new TestConcurrentServerRunner();
        assertFalse("Initially the runner must not be running", runner.isRunning());

        // Use reflection to flip the private 'running' flag to true.
        Field runningField = ConcurrentServerRunner.class.getDeclaredField("running");
        runningField.setAccessible(true);
        runningField.setBoolean(runner, true);

        // Now isRunning() should report true.
        assertTrue("After setting the flag, the runner must report running", runner.isRunning());

        // Reset the flag to false and verify the method reflects the change.
        runningField.setBoolean(runner, false);
        assertFalse("After clearing the flag, the runner must report not running", runner.isRunning());
    }
}
