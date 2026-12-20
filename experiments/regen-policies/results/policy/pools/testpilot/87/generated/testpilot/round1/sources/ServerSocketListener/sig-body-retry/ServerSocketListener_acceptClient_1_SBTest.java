package ch.qos.logback.core.net.server;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Tests the {@code acceptClient()} method of {@link ServerSocketListener}.
 * The test verifies that:
 * <ul>
 *   <li>The underlying {@link ServerSocket} is asked to accept a connection.</li>
 *   <li>The remote address string passed to {@code createClient} corresponds to the
 *       socket's remote address.</li>
 *   <li>The value returned by {@code createClient} is returned unchanged by
 *       {@code acceptClient()}.</li>
 * </ul>
 */
public class ServerSocketListener_acceptClient_1_SBTest {

    /** Simple {@link Client} implementation used only for the test. */
    private static class DummyClient extends Client {
        private final String payload;

        DummyClient(String payload) {
            this.payload = payload;
        }

        String getPayload() {
            return payload;
        }
    }

    @Test
    public void testAcceptClient() throws IOException, NoSuchFieldException, IllegalAccessException {
        // ----- arrange -------------------------------------------------------
        // Mock the ServerSocket and the client Socket
        ServerSocket mockServerSocket = Mockito.mock(ServerSocket.class);
        Socket mockClientSocket = Mockito.mock(Socket.class);

        // Prepare a remote address for the client socket
        InetSocketAddress remoteAddress = new InetSocketAddress("127.0.0.1", 12345);
        Mockito.when(mockClientSocket.getRemoteSocketAddress()).thenReturn(remoteAddress);

        // When accept() is called on the server socket, return the mocked client socket
        Mockito.when(mockServerSocket.accept()).thenReturn(mockClientSocket);

        // Capture the arguments passed to createClient
        final String[] capturedRemote = new String[1];
        final Socket[] capturedSocket = new Socket[1];

        // Create a concrete listener that overrides createClient
        ServerSocketListener<DummyClient> listener = new ServerSocketListener<DummyClient>(mockServerSocket) {
            @Override
            protected DummyClient createClient(String remoteAddress, Socket socket) {
                capturedRemote[0] = remoteAddress;
                capturedSocket[0] = socket;
                return new DummyClient("clientCreated");
            }
        };

        // Inject the mocked ServerSocket into the listener via reflection (defensive – the constructor already set it)
        Field serverSocketField = ServerSocketListener.class.getDeclaredField("serverSocket");
        serverSocketField.setAccessible(true);
        serverSocketField.set(listener, mockServerSocket);

        // ----- act -----------------------------------------------------------
        DummyClient result = listener.acceptClient();

        // ----- assert ---------------------------------------------------------
        // The result must be the value returned by createClient
        assertNotNull(result);
        assertEquals("clientCreated", result.getPayload());

        // The socket passed to createClient must be the same mock we prepared
        assertSame(mockClientSocket, capturedSocket[0]);

        // The remote address string must contain host and port information
        assertNotNull(capturedRemote[0]);
        assertThat(capturedRemote[0], allOf(containsString("127.0.0.1"), containsString("12345")));

        // Verify that accept() was indeed invoked on the ServerSocket
        Mockito.verify(mockServerSocket, Mockito.times(1)).accept();
    }
}
