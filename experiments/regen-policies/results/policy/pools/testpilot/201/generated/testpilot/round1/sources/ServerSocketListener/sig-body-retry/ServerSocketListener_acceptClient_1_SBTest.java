package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketAddress;

/**
 * Tests the {@link ServerSocketListener#acceptClient()} method.
 */
public class ServerSocketListener_acceptClient_1_SBTest {

    /**
     * Minimal concrete {@link ServerSocketListener.Client} implementation used by the test.
     */
    private static class SimpleClient extends ServerSocketListener.Client {
        SimpleClient(ServerSocketListener<?> listener, Socket socket) {
            super(listener, socket);
        }

        /** No‑op run implementation – not needed for this test. */
        @Override
        public void run() {
            // nothing
        }

        /** Return the remote address string for easy assertion. */
        @Override
        public String toString() {
            return remoteAddress;
        }
    }

    /**
     * A minimal concrete implementation of {@link ServerSocketListener}
     * that creates {@link SimpleClient} instances.
     */
    private static class TestListener extends ServerSocketListener<SimpleClient> {
        TestListener(ServerSocket serverSocket) {
            super(serverSocket);
        }

        @Override
        protected SimpleClient createClient(String remoteAddress, Socket socket) {
            // The SimpleClient extracts the remote address from the socket itself,
            // so we simply forward the listener and socket.
            return new SimpleClient(this, socket);
        }
    }

    @Test
    public void testAcceptClient() throws IOException {
        // Mock the low‑level networking objects.
        ServerSocket mockServerSocket = Mockito.mock(ServerSocket.class);
        Socket mockSocket = Mockito.mock(Socket.class);
        SocketAddress mockRemoteAddress = Mockito.mock(SocketAddress.class);

        // Define the behaviour of the mocks.
        Mockito.when(mockServerSocket.accept()).thenReturn(mockSocket);
        Mockito.when(mockSocket.getRemoteSocketAddress()).thenReturn(mockRemoteAddress);
        Mockito.when(mockRemoteAddress.toString()).thenReturn("/127.0.0.1:12345");

        // Create the listener under test.
        TestListener listener = new TestListener(mockServerSocket);

        // Invoke the method under test.
        SimpleClient client = listener.acceptClient();

        // Verify that the client returned contains the expected remote address.
        assertThat(client.toString(), is("/127.0.0.1:12345"));

        // Verify interactions with the mocks.
        Mockito.verify(mockServerSocket, Mockito.times(1)).accept();
        Mockito.verify(mockSocket, Mockito.times(1)).getRemoteSocketAddress();
        // Ensure the socket is not closed by acceptClient (the listener is responsible for later cleanup).
        Mockito.verify(mockSocket, Mockito.never()).close();
    }
}
