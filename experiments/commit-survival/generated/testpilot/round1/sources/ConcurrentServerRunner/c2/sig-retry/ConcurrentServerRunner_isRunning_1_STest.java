package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.ConcurrentServerRunner;
import ch.qos.logback.core.net.server.ServerRunner;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.net.ServerSocket;

/**
 * Tests for {@link ConcurrentServerRunner#isRunning()}.
 */
public class ConcurrentServerRunner_isRunning_1_STest {

    /**
     * Concrete implementation of the abstract {@link ConcurrentServerRunner}
     * used only for testing the {@code isRunning()} behaviour.
     */
    private static class TestConcurrentServerRunner extends ConcurrentServerRunner {

        TestConcurrentServerRunner(ServerSocket serverSocket, ServerRunner serverRunner) {
            super(serverSocket, serverRunner);
        }

        /**
         * The abstract {@code run()} method is implemented by delegating to the
         * parent implementation (which contains the actual server‑loop logic).
         */
        @Override
        public void run() {
            super.run();
        }
    }

    @Test
    public void testIsRunning() throws Exception {
        // Create a real ServerSocket bound to an arbitrary free port.
        ServerSocket serverSocket = new ServerSocket(0);
        try {
            // Mock the ServerRunner that would handle incoming connections.
            ServerRunner mockServerRunner = Mockito.mock(ServerRunner.class);

            // Instantiate the concrete test subclass.
            ConcurrentServerRunner runner = new TestConcurrentServerRunner(serverSocket, mockServerRunner);

            // Initially the runner must not be running.
            assertFalse("Runner should be stopped before start()", runner.isRunning());

            // Start the runner – this should set the internal flag to true.
            runner.start();

            // Give the background thread a moment to update the flag.
            Thread.sleep(100);

            assertTrue("Runner should be running after start()", runner.isRunning());

            // Stop the runner – this should clear the flag.
            runner.stop();

            // Allow time for the stop logic to complete.
            Thread.sleep(100);

            assertFalse("Runner should be stopped after stop()", runner.isRunning());
        } finally {
            // Ensure the socket is always closed.
            serverSocket.close();
        }
    }
}
