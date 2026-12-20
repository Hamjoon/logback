package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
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
     * Verifies that {@code acceptClient()} obtains a socket from the underlying
     * {@link ServerSocket}, extracts the remote address and forwards both to
     * {@code createClient(...)}. The returned value from {@code createClient}
     * should be propagated to the caller.
     */
    @Test
    public void testAcceptClient() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Mock the low‑level networking objects.
        ServerSocket mockServerSocket = Mockito.mock(ServerSocket.class);
        Socket mockSocket = Mockito.mock(Socket.class);
        SocketAddress mockRemoteAddress = Mockito.mock(SocketAddress.class);

        // Define the behaviour of the mocks.
        Mockito.when(mockServerSocket.accept()).thenReturn(mockSocket);
        Mockito.when(mockSocket.getRemoteSocketAddress()).thenReturn(mockRemoteAddress);
        Mockito.when(mockRemoteAddress.toString()).thenReturn("remoteHost/127.0.0.1:12345");

        // Concrete listener that records the arguments passed to createClient.
        // Use a raw type to avoid dealing with the generic bound (T extends Client).
        class TestListener extends ServerSocketListener {
            TestListener(ServerSocket serverSocket) {
                super(serverSocket); // invoke the protected constructor
            }

            @Override
            protected Object createClient(String remoteAddress, Socket socket) {
                // Return a deterministic value that includes the remote address.
                return "client:" + remoteAddress;
            }
        }

        ServerSocketListener listener = new TestListener(mockServerSocket);

        // ----- Act -----------------------------------------------------------
        String result = (String) listener.acceptClient();

        // ----- Assert --------------------------------------------------------
        // The result should contain the string returned by createClient.
        assertEquals("client:remoteHost/127.0.0.1:12345", result);

        // Verify interactions with the mocks.
        Mockito.verify(mockServerSocket, Mockito.times(1)).accept();
        Mockito.verify(mockSocket, Mockito.times(1)).getRemoteSocketAddress();
        Mockito.verify(mockRemoteAddress, Mockito.times(1)).toString();
    }
}
