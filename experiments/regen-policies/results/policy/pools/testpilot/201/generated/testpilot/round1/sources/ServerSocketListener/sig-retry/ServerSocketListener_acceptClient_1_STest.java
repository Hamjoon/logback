package ch.qos.logback.core.net.server;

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

    /**
     * Minimal {@link ServerSocketListener.Client} implementation used for the test.
     */
    private static class DummyClient implements ServerSocketListener.Client {
        // No behaviour needed for this test.
    }

    /**
     * Concrete {@link ServerSocketListener} that delegates client creation to a supplied
     * {@link ServerSocketListener.ClientFactory}. This allows us to inject a mock factory.
     */
    private static class TestListener extends ServerSocketListener<DummyClient> {

        private final ClientFactory<DummyClient> clientFactory;

        TestListener(ServerSocket serverSocket, ClientFactory<DummyClient> clientFactory) {
            super(serverSocket);
            this.clientFactory = clientFactory;
        }

        @Override
        protected ClientFactory<DummyClient> getClientFactory() {
            return clientFactory;
        }
    }

    @Test
    public void testAcceptClient() throws Exception {
        // Create a server socket bound to an arbitrary free port.
        try (ServerSocket serverSocket = new ServerSocket(0)) {

            // Mock a ClientFactory that returns a known sentinel value.
            @SuppressWarnings("unchecked")
            ServerSocketListener.ClientFactory<DummyClient> mockFactory =
                    (ServerSocketListener.ClientFactory<DummyClient>) Mockito.mock(ServerSocketListener.ClientFactory.class);
            DummyClient sentinel = new DummyClient();
            Mockito.when(mockFactory.createClient(Mockito.any(Socket.class))).thenReturn(sentinel);

            // Instantiate the concrete listener with the real ServerSocket and the mocked factory.
            TestListener listener = new TestListener(serverSocket, mockFactory);

            // Holder for the result returned by acceptClient().
            AtomicReference<DummyClient> result = new AtomicReference<>();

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

            // Verify that the listener returned the sentinel value supplied by the mock factory.
            assertSame("The client returned by acceptClient() should be the sentinel", sentinel, result.get());

            // Ensure the factory was invoked exactly once with a Socket argument.
            Mockito.verify(mockFactory, Mockito.times(1)).createClient(Mockito.any(Socket.class));
        }
    }
}
