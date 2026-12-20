package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.ServerSocketListener;
import ch.qos.logback.core.net.server.ServerSocketListener.ClientFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Tests the {@link ServerSocketListener#acceptClient()} method.
 */
public class ServerSocketListener_acceptClient_1_STest {

    @Test
    public void testAcceptClient() throws Exception {
        // Create a server socket bound to an arbitrary free port.
        try (ServerSocket serverSocket = new ServerSocket(0)) {

            // Mock a ClientFactory that returns a known sentinel value.
            @SuppressWarnings("unchecked")
            ClientFactory<String> mockFactory = (ClientFactory<String>) Mockito.mock(ClientFactory.class);
            Mockito.when(mockFactory.createClient(Mockito.any(Socket.class))).thenReturn("mock-client");

            // Instantiate the listener with the real ServerSocket and the mocked factory.
            ServerSocketListener<String> listener = new ServerSocketListener<>(serverSocket, mockFactory);

            // Holder for the result returned by acceptClient().
            AtomicReference<String> result = new AtomicReference<>();

            // Run acceptClient() in a separate thread because it blocks until a client connects.
            Thread acceptThread = new Thread(() -> {
                try {
                    result.set(listener.acceptClient());
                } catch (IOException e) {
                    // Propagate the exception as a runtime one for the test thread.
                    throw new RuntimeException(e);
                }
            });
            acceptThread.start();

            // Give the accept thread a moment to start and block on accept().
            Thread.sleep(100);

            // Connect a client socket to the server socket – this will unblock acceptClient().
            try (Socket client = new Socket("localhost", serverSocket.getLocalPort())) {
                // No data exchange needed; the mere connection is sufficient.
            }

            // Wait for the accept thread to finish (with a timeout to avoid hanging tests).
            acceptThread.join(2000);
            assertFalse("Accept thread should have terminated", acceptThread.isAlive());

            // Verify that the listener returned the value supplied by the mock factory.
            assertEquals("mock-client", result.get());

            // Ensure the factory was invoked exactly once with a Socket argument.
            Mockito.verify(mockFactory, Mockito.times(1)).createClient(Mockito.any(Socket.class));
        }
    }
}
