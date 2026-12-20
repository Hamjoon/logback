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
     * Minimal {@link ServerSocketListener.Client} implementation that simply
     * stores the remote address string.
     */
    private static class DummyClient implements ServerSocketListener.Client {
        private final String remoteAddress;

        DummyClient(String remoteAddress) {
            this.remoteAddress = remoteAddress;
        }

        @Override
        public void close() throws IOException {
            // No resources to release for the dummy implementation.
        }

        @Override
        public String toString() {
            return remoteAddress;
        }
    }

    /**
     * A minimal concrete implementation of {@link ServerSocketListener}
     * that creates a {@link DummyClient} from the remote address.
     */
    private static class TestListener extends ServerSocketListener<DummyClient> {

        TestListener(ServerSocket serverSocket) {
            super(serverSocket);
        }

        @Override
        protected DummyClient createClient(String remoteAddress, Socket socket) {
            // For the purpose of the test we just wrap the remote address.
            return new DummyClient(remoteAddress);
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
        DummyClient client = listener.acceptClient();

        // Assert – the returned client should contain the string we supplied.
        assertThat(client.toString(), is("remoteHost/127.0.0.1:12345"));

        // Verify interactions with the mocks.
        Mockito.verify(mockServerSocket, Mockito.times(1)).accept();
        Mockito.verify(mockSocket, Mockito.times(1)).getRemoteSocketAddress();
        // No socket close is performed by acceptClient(), so we do not verify CloseUtil here.
    }
}
