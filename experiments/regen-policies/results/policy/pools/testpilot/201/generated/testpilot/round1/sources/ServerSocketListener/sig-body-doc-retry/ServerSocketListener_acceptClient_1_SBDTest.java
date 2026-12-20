package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import org.mockito.Mockito;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Tests the {@code acceptClient()} method of {@link ServerSocketListener}.
 */
public class ServerSocketListener_acceptClient_1_SBDTest {

    /**
     * Minimal concrete {@link Client} implementation used only for the test.
     */
    private static class TestClient extends Client {
        TestClient(String remoteHost, Socket socket) {
            super(remoteHost, socket);
        }

        @Override
        public void run() {
            // No‑op – we never start the client thread in this test.
        }
    }

    @Test
    public void testAcceptClient() throws Exception {
        // ----- arrange -------------------------------------------------------
        // Mock the ServerSocket that the listener will use.
        ServerSocket mockServerSocket = Mockito.mock(ServerSocket.class);
        // Mock the client Socket that will be returned by ServerSocket.accept().
        Socket mockClientSocket = Mockito.mock(Socket.class);
        // Prepare a remote address that the client socket will report.
        InetSocketAddress remoteAddress = new InetSocketAddress("localhost", 12345);
        Mockito.when(mockClientSocket.getRemoteSocketAddress()).thenReturn(remoteAddress);
        // When the listener calls accept(), return the mocked client socket.
        Mockito.when(mockServerSocket.accept()).thenReturn(mockClientSocket);

        // Create a concrete listener that returns a {@link TestClient}.
        ServerSocketListener<TestClient> listener = new ServerSocketListener<TestClient>(mockServerSocket) {
            @Override
            protected TestClient createClient(String remoteAddress, Socket socket) {
                return new TestClient(remoteAddress, socket);
            }
        };

        // ----- act -----------------------------------------------------------
        TestClient client = listener.acceptClient();

        // ----- assert --------------------------------------------------------
        // The client should have received the remote address string.
        String remote = client.getRemoteHost(); // inherited from Client
        assertThat(remote, Matchers.containsString("localhost"));
        assertThat(remote, Matchers.containsString("12345"));
    }
}
