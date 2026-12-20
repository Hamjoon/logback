package ch.qos.logback.core.net.server;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

import static org.junit.Assert.*;

public class ConcurrentServerRunner_isRunning_1_SBDTest {

    @Test
    public void testIsRunning() throws Exception {
        // Arrange: create a real ServerSocket bound to an arbitrary free port
        ServerSocket serverSocket = new ServerSocket(0);
        ContextAwareBase context = new ContextAwareBase();

        // Wrap the ServerSocket in the Logback ServerListener implementation
        ServerListener listener = new ServerSocketListener(serverSocket);

        // Create a concrete instance of the abstract ConcurrentServerRunner
        ConcurrentServerRunner runner = new ConcurrentServerRunner(listener, context) {
            @Override
            protected void configureClient(Client client) throws IOException {
                // No‑op implementation – we never actually accept connections in this test
                // The client socket is not used, but we must provide the method to satisfy the abstract contract.
            }
        };

        // Initially the runner must not be running
        assertFalse("Runner should be stopped before start()", runner.isRunning());

        // Act: start the runner
        runner.start();

        // Give the background thread a moment to become visible
        Thread.sleep(100);

        // Assert: after start() the runner reports running
        assertTrue("Runner should be running after start()", runner.isRunning());

        // Act: stop the runner
        runner.stop();

        // Give the background thread a moment to terminate
        Thread.sleep(100);

        // Assert: after stop() the runner reports not running
        assertFalse("Runner should be stopped after stop()", runner.isRunning());

        // Clean‑up
        serverSocket.close();
    }
}
