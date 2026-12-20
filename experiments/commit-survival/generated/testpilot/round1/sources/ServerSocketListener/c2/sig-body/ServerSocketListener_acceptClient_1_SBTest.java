package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketAddress;

/**
 * Tests the {@code acceptClient()} method of {@link ServerSocketListener}.
 * The test verifies that the socket returned by {@code ServerSocket.accept()}
 * is handed to {@code createClient(...)} together with the correctly
 * stringified remote address, and that the value returned by
 * {@code createClient(...)} is propagated to the caller.
 */
public class ServerSocketListener_acceptClient_1_SBTest {

    /**
     * Minimal concrete implementation of {@link ServerSocketListener}
     * that records the arguments passed to {@code createClient(...)} and
     * returns a deterministic value.
     */
    private static class TestListener extends ServerSocketListener<String> {
        private final ServerSocket serverSocket;
        String capturedRemoteAddress;
        Socket capturedSocket;

        TestListener(ServerSocket serverSocket) {
            this.serverSocket = serverSocket;
        }

        @Override
        protected String createClient(String remoteAddress, Socket socket) {
            // Record the parameters for later assertions
            this.capturedRemoteAddress = remoteAddress;
            this.capturedSocket = socket;
            // Return a value that encodes the remote address – this makes the
            // test independent of the actual implementation of socketAddressToString().
            return "client:" + remoteAddress;
        }

        @Override
        public ServerSocket getServerSocket() {
            // ServerSocketListener uses the protected field directly, but some
            // versions expose a getter; we provide it for safety.
            return this.serverSocket;
        }
    }

    @Test
    public void testAcceptClient() throws IOException {
        // Arrange: mock the ServerSocket, the accepted Socket and its remote address.
        ServerSocket mockServerSocket = Mockito.mock(ServerSocket.class);
        Socket mockSocket = Mockito.mock(Socket.class);
        SocketAddress mockRemoteAddress = Mockito.mock(SocketAddress.class);

        Mockito.when(mockServerSocket.accept()).thenReturn(mockSocket);
        Mockito.when(mockSocket.getRemoteSocketAddress()).thenReturn(mockRemoteAddress);
        Mockito.when(mockRemoteAddress.toString()).thenReturn("remoteHost/127.0.0.1:1234");

        // Create the listener under test, injecting the mocked ServerSocket.
        TestListener listener = new TestListener(mockServerSocket);

        // Act: invoke the method under test.
        String result = listener.acceptClient();

        // Assert: the result must be the value returned by createClient(...).
        assertEquals("client:remoteHost/127.0.0.1:1234", result);

        // Verify that createClient received the correct arguments.
        assertEquals("remoteHost/127.0.0.1:1234", listener.capturedRemoteAddress);
        assertSame(mockSocket, listener.capturedSocket);

        // Verify that ServerSocket.accept() was called exactly once.
        Mockito.verify(mockServerSocket, Mockito.times(1)).accept();
    }
}
