package ch.qos.logback.core.net.server;

import org.junit.Test;
import org.mockito.Mockito;

import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketAddress;

import static org.junit.Assert.assertEquals;

/**
 * Tests the {@link ServerSocketListener#toString()} implementation.
 */
public class ServerSocketListener_toString_3_SBTest {

    @Test
    public void testToString() throws Exception {
        // Arrange: mock a ServerSocket that returns a known local address.
        ServerSocket mockServerSocket = Mockito.mock(ServerSocket.class);
        InetSocketAddress fakeAddress = new InetSocketAddress("127.0.0.1", 9999);
        Mockito.when(mockServerSocket.getLocalSocketAddress()).thenReturn(fakeAddress);

        // Create a concrete instance of the abstract ServerSocketListener.
        ServerSocketListener listener = new ServerSocketListener(mockServerSocket) {
            @Override
            protected void acceptConnection(Socket socket) throws Exception {
                // No‑op for the purpose of this test.
            }

            @Override
            protected void createClient(String clientName, Socket socket) throws Exception {
                // No‑op for the purpose of this test.
            }

            // Expose the protected utility method so we can compute the expected value.
            public String exposeSocketAddressToString(SocketAddress sa) {
                return socketAddressToString(sa);
            }
        };

        // Act: invoke toString().
        String actual = listener.toString();

        // Assert: the result must be the string produced by socketAddressToString().
        String expected = listener.exposeSocketAddressToString(fakeAddress);
        assertEquals(expected, actual);
    }
}
