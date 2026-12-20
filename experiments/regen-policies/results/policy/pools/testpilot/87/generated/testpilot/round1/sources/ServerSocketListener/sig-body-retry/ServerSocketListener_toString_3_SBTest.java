package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.SocketAddress;

/**
 * Tests for {@link ServerSocketListener#toString()}.
 */
public class ServerSocketListener_toString_3_SBTest {

    @Test
    public void testToString() throws Exception {
        // Arrange: create a mock ServerSocket that returns a known local address
        ServerSocket mockServerSocket = Mockito.mock(ServerSocket.class);
        SocketAddress fakeAddress = new InetSocketAddress("localhost", 12345);
        Mockito.when(mockServerSocket.getLocalSocketAddress()).thenReturn(fakeAddress);

        // ServerSocketListener is abstract, so we create an anonymous concrete subclass.
        ServerSocketListener listener = new ServerSocketListener(mockServerSocket, null) {
            @Override
            public void run() {
                // No‑op for test – the run method is not used by toString().
            }
        };

        // Act: invoke toString()
        String result = listener.toString();

        // Assert: the string should be the host and port of the fake address
        assertEquals("localhost:12345", result);
    }
}
