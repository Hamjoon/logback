package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.ServerSocketListener;
import ch.qos.logback.core.net.server.ServerRunner;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.net.InetSocketAddress;
import java.net.ServerSocket;

/**
 * Tests the {@link ServerSocketListener#toString()} implementation.
 */
public class ServerSocketListener_toString_3_SBDTest {

    @Test
    public void testToString() throws Exception {
        // Arrange: create a mock ServerSocket that returns a known local address
        ServerSocket mockSocket = Mockito.mock(ServerSocket.class);
        InetSocketAddress expectedAddress = new InetSocketAddress("127.0.0.1", 12345);
        Mockito.when(mockSocket.getLocalSocketAddress()).thenReturn(expectedAddress);

        // Arrange: mock a ServerRunner (its behaviour is irrelevant for toString)
        ServerRunner mockRunner = Mockito.mock(ServerRunner.class);

        // Act: instantiate the listener with the mocked socket and runner.
        // ServerSocketListener is abstract, so we create an anonymous concrete subclass.
        ServerSocketListener listener = new ServerSocketListener(mockSocket, mockRunner) {
            @Override
            public void run() {
                // No‑op implementation for the abstract method.
            }
        };

        // Assert: toString should delegate to socketAddressToString and return the address string
        String actual = listener.toString();
        assertEquals("The toString() result should match the socket's local address string",
                     expectedAddress.toString(), actual);
    }
}
