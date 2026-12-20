package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import org.mockito.Mockito;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Tests the {@code acceptClient()} method of {@link ServerSocketListener}.
 */
public class ServerSocketListener_acceptClient_1_SBDTest {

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

        // Create a concrete listener that simply returns the remote address string.
        ServerSocketListener<String> listener = new ServerSocketListener<String>() {
            @Override
            protected String createClient(String remoteAddress, Socket socket) {
                // For the purpose of the test we just return the address string.
                return remoteAddress;
            }
        };

        // Inject the mocked ServerSocket into the listener via reflection.
        Field serverSocketField = ServerSocketListener.class.getDeclaredField("serverSocket");
        serverSocketField.setAccessible(true);
        serverSocketField.set(listener, mockServerSocket);

        // ----- act -----------------------------------------------------------
        String client = listener.acceptClient();

        // ----- assert --------------------------------------------------------
        // The returned string should contain the host name and the port.
        assertThat(client, Matchers.containsString("localhost"));
        assertThat(client, Matchers.containsString("12345"));
    }
}
