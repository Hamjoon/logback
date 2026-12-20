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

        // Create a concrete instance of the abstract ConcurrentServerRunner
        ConcurrentServerRunner runner = new ConcurrentServerRunner(serverSocket, context) {
            @Override
            protected void handleConnection(Socket socket) throws IOException {
                // No‑op implementation – we never actually accept connections in this test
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
