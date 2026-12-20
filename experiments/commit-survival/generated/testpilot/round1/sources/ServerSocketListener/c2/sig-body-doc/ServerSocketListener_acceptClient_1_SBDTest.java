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
public class ServerSocketListener_acceptClient_1_SBDTest {

    /**
     * A minimal concrete implementation of {@link ServerSocketListener}
     * that simply returns the remote address string as the client object.
     */
    private static class TestListener extends ServerSocketListener<String> {
        TestListener(ServerSocket serverSocket) {
            // ServerSocketListener declares the field as protected, so we can assign it directly.
            this.serverSocket = serverSocket;
        }

        @Override
        protected String createClient(String remoteAddress, Socket socket) {
            // For the purpose of the test we just return the remote address.
            return remoteAddress;
        }
    }

    @Test
    public void testAcceptClient() throws IOException {
        // Arrange – mock the low‑level networking objects.
        ServerSocket mockServerSocket = Mockito.mock(ServerSocket.class);
        Socket mockSocket = Mockito.mock(Socket.class);
        SocketAddress mockRemoteAddress = Mockito.mock(SocketAddress.class);

        // Define the behaviour of the mocks.
        Mockito.when(mockServerSocket.accept()).thenReturn(mockSocket);
        Mockito.when(mockSocket.getRemoteSocketAddress()).thenReturn(mockRemoteAddress);
        Mockito.when(mockRemoteAddress.toString()).thenReturn("remoteHost/127.0.0.1:12345");

        // Create the listener under test.
        TestListener listener = new TestListener(mockServerSocket);

        // Act – invoke the method under test.
        String client = listener.acceptClient();

        // Assert – the returned client should be the string we supplied.
        assertThat(client, is("remoteHost/127.0.0.1:12345"));

        // Verify interactions with the mocks.
        Mockito.verify(mockServerSocket, Mockito.times(1)).accept();
        Mockito.verify(mockSocket, Mockito.times(1)).getRemoteSocketAddress();
        // No socket close is performed by acceptClient(), so we do not verify CloseUtil here.
    }
}
