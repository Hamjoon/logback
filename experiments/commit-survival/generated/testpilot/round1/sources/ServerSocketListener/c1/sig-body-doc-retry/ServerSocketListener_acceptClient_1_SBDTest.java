package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Tests the {@link ServerSocketListener#acceptClient()} method.
 */
public class ServerSocketListener_acceptClient_1_SBDTest {

    /**
     * Minimal {@link Client} implementation used only for the test.
     */
    private static class DummyClient extends Client {
        public DummyClient(String remoteHost, Socket socket) {
            super(remoteHost, socket);
        }

        @Override
        public void run() {
            // no‑op – not needed for this test
        }

        @Override
        public String toString() {
            // expose the remote host for easy assertion
            return getRemoteHost();
        }

        /**
         * {@link Client} keeps the remote host in a protected field named
         * {@code remoteHost}.  Because the field is protected we can expose it
         * through a public accessor.
         */
        public String getRemoteHost() {
            return super.remoteHost;
        }
    }

    @Test
    public void testAcceptClient() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Mock the ServerSocket that the listener will use.
        ServerSocket mockServerSocket = Mockito.mock(ServerSocket.class);
        // Mock the client Socket returned by ServerSocket.accept().
        Socket mockClientSocket = Mockito.mock(Socket.class);
        // Use a real InetSocketAddress for the remote address.
        InetSocketAddress remoteAddress = new InetSocketAddress("127.0.0.1", 12345);

        // Stub the behavior of the mocks.
        Mockito.when(mockServerSocket.accept()).thenReturn(mockClientSocket);
        Mockito.when(mockClientSocket.getRemoteSocketAddress()).thenReturn(remoteAddress);

        // Create a concrete listener that returns a DummyClient.
        ServerSocketListener<DummyClient> listener = new ServerSocketListener<DummyClient>(mockServerSocket) {
            @Override
            protected DummyClient createClient(String remoteAddr, Socket socket) {
                // Return a DummyClient that simply records the remote address.
                return new DummyClient(remoteAddr, socket);
            }
        };

        // ----- Act -----------------------------------------------------------
        DummyClient result = listener.acceptClient();

        // ----- Assert --------------------------------------------------------
        // The result should not be null and its string representation must match
        // the remote address supplied by the mocked socket.
        assertNotNull(result);
        assertEquals(remoteAddress.toString(), result.toString());

        // Verify that the mocked methods were invoked exactly once.
        Mockito.verify(mockServerSocket, Mockito.times(1)).accept();
        Mockito.verify(mockClientSocket, Mockito.times(1)).getRemoteSocketAddress();

        // Ensure that no unexpected interactions occurred.
        Mockito.verifyNoMoreInteractions(mockServerSocket, mockClientSocket);
    }
}
