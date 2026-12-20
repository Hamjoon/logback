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
     * Minimal concrete {@link Client} implementation used only for the test.
     */
    private static class DummyClient extends Client {
        private final String remoteAddress;

        DummyClient(String remoteAddress) {
            this.remoteAddress = remoteAddress;
        }

        String getRemoteAddress() {
            return remoteAddress;
        }

        @Override
        public String toString() {
            return "client:" + remoteAddress;
        }
    }

    /**
     * Minimal concrete implementation of {@link ServerSocketListener}
     * that records the arguments passed to {@code createClient(...)} and
     * returns a deterministic {@link DummyClient} instance.
     */
    private static class TestListener extends ServerSocketListener<DummyClient> {
        private final ServerSocket serverSocket;
        String capturedRemoteAddress;
        Socket capturedSocket;

        TestListener(ServerSocket serverSocket) {
            super(serverSocket);               // invoke the proper superclass constructor
            this.serverSocket = serverSocket; // keep a reference for possible future use
        }

        @Override
        protected DummyClient createClient(String remoteAddress, Socket socket) {
            // Record the parameters for later assertions
            this.capturedRemoteAddress = remoteAddress;
            this.capturedSocket = socket;
            // Return a deterministic client instance
            return new DummyClient(remoteAddress);
        }

        @Override
        public ServerSocket getServerSocket() {
            // Some versions expose a getter; we provide it for safety.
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
        DummyClient result = listener.acceptClient();

        // Assert: the result must be the value returned by createClient(...).
        assertEquals("client:remoteHost/127.0.0.1:1234", result.toString());
        assertEquals("remoteHost/127.0.0.1:1234", result.getRemoteAddress());

        // Verify that createClient received the correct arguments.
        assertEquals("remoteHost/127.0.0.1:1234", listener.capturedRemoteAddress);
        assertSame(mockSocket, listener.capturedSocket);

        // Verify that ServerSocket.accept() was called exactly once.
        Mockito.verify(mockServerSocket, Mockito.times(1)).accept();
    }
}
