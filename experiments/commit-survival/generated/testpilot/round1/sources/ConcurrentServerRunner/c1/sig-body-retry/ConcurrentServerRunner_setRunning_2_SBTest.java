package ch.qos.logback.core.net.server;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.net.Socket;

/**
 * Tests the protected {@code setRunning(boolean)} method of {@link ConcurrentServerRunner}.
 * The test creates a concrete subclass of {@code ConcurrentServerRunner} (since the
 * original class is abstract) and verifies that the internal {@code running} flag is
 * updated correctly.
 */
public class ConcurrentServerRunner_setRunning_2_SBTest {

    /**
     * Minimal concrete implementation of {@link ConcurrentServerRunner} required for testing.
     * All abstract methods are stubbed out.
     */
    private static class TestRunner extends ConcurrentServerRunner {

        @Override
        protected void processConnection(Socket socket) {
            // No‑op for the purpose of this test.
        }

        @Override
        protected void configureClient(ConcurrentServerRunner.Client client) {
            // No‑op for the purpose of this test.
        }
    }

    @Test
    public void testSetRunning() throws Exception {
        TestRunner runner = new TestRunner();

        // By default the runner should not be running.
        assertFalse("Runner should start in a non‑running state", getRunningFlag(runner));

        // Set to true and verify.
        runner.setRunning(true);
        assertTrue("Runner should be running after setRunning(true)", getRunningFlag(runner));

        // Set back to false and verify.
        runner.setRunning(false);
        assertFalse("Runner should not be running after setRunning(false)", getRunningFlag(runner));
    }

    /**
     * Uses reflection to read the {@code running} field from the given runner instance.
     *
     * @param runner the {@link ConcurrentServerRunner} instance
     * @return the current value of the {@code running} flag
     * @throws Exception if reflection fails
     */
    private static boolean getRunningFlag(ConcurrentServerRunner runner) throws Exception {
        Field runningField = ConcurrentServerRunner.class.getDeclaredField("running");
        runningField.setAccessible(true);
        return runningField.getBoolean(runner);
    }
}
