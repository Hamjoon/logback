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

        // Create a concrete listener that overrides createClient to return a
        // predictable value.  The protected field `serverSocket` is set via an
        // instance initializer block (it is protected in the real class).
        ServerSocketListener<String> listener = new ServerSocketListener<String>() {
            {
                // initialise the protected serverSocket field
                this.serverSocket = mockServerSocket;
            }

            @Override
            protected String createClient(String remoteAddr, Socket socket) {
                // For the purpose of the test we simply return the remote address
                // prefixed with a marker.
                return "Created:" + remoteAddr;
            }
        };

        // ----- Act -----------------------------------------------------------
        String result = listener.acceptClient();

        // ----- Assert --------------------------------------------------------
        // The result should contain the string we built in createClient().
        assertEquals("Created:" + remoteAddress.toString(), result);

        // Verify that the mocked methods were invoked exactly once.
        Mockito.verify(mockServerSocket, Mockito.times(1)).accept();
        Mockito.verify(mockClientSocket, Mockito.times(1)).getRemoteSocketAddress();

        // Ensure that no unexpected interactions occurred.
        Mockito.verifyNoMoreInteractions(mockServerSocket, mockClientSocket);
    }
}
