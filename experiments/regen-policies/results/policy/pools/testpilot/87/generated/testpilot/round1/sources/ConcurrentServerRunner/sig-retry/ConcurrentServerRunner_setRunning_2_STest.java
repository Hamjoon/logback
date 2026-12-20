package ch.qos.logback.core.net.server;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.net.Socket;
import java.io.IOException;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

/**
 * Tests the protected {@code setRunning(boolean)} method of {@link ConcurrentServerRunner}.
 */
public class ConcurrentServerRunner_setRunning_2_STest {

    /** Minimal {@link Client} implementation – only needed to satisfy the generic type. */
    private static class DummyClient extends Client {
        DummyClient() throws IOException {
            // An unconnected socket is sufficient for the super‑constructor.
            super(new Socket());
        }

        @Override
        public void run() {
            // No behaviour required for this test.
        }

        @Override
        public void close() throws IOException {
            // No behaviour required for this test.
        }
    }

    /** Minimal {@link ServerListener} implementation – no callbacks are needed. */
    private static class DummyServerListener implements ServerListener {
        // All methods are optional for this test; provide empty implementations if any.
    }

    /** Concrete runner that supplies the required constructor arguments and implements the abstract method. */
    private static class TestRunner extends ConcurrentServerRunner<DummyClient> {
        TestRunner(ServerListener listener, Executor executor) {
            super(listener, executor);
        }

        @Override
        protected void configureClient(DummyClient client) {
            // No configuration needed for this test.
        }
    }

    @Test
    public void testSetRunning() throws Exception {
        ServerListener listener = new DummyServerListener();
        Executor executor = Executors.newSingleThreadExecutor();

        // Create a concrete instance of the abstract runner.
        ConcurrentServerRunner<DummyClient> runner = new TestRunner(listener, executor);

        // Access the protected 'running' field via reflection.
        Field runningField = ConcurrentServerRunner.class.getDeclaredField("running");
        runningField.setAccessible(true);

        // Initially the runner should not be running.
        assertFalse("Runner should start as not running", (Boolean) runningField.get(runner));

        // Set to true and verify.
        runner.setRunning(true);
        assertTrue("Runner should be running after setRunning(true)", (Boolean) runningField.get(runner));

        // Set to false and verify.
        runner.setRunning(false);
        assertFalse("Runner should not be running after setRunning(false)", (Boolean) runningField.get(runner));

        // Clean up the executor to avoid thread leaks.
        if (executor instanceof java.util.concurrent.ExecutorService) {
            ((java.util.concurrent.ExecutorService) executor).shutdownNow();
        }
    }
}
