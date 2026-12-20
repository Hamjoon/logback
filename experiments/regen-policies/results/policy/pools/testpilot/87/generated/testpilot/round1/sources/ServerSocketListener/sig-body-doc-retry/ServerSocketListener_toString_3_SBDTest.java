package ch.qos.logback.core.net.server;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.net.ServerSocket;
import java.net.InetSocketAddress;

/**
 * Tests the {@link ServerSocketListener#toString()} implementation.
 */
public class ServerSocketListener_toString_3_SBDTest {

    /**
     * Minimal concrete implementation of the abstract {@link ServerSocketListener}
     * that is sufficient for exercising {@code toString()}.
     */
    private static class ConcreteServerSocketListener extends ServerSocketListener {
        ConcreteServerSocketListener(ServerSocket socket, ServerRunner runner) {
            super(socket, runner);
        }

        // The abstract class defines a {@code run()} method that must be implemented.
        // For the purpose of this test the body can be empty.
        @Override
        public void run() {
            // no‑op
        }
    }

    @Test
    public void testToString() throws Exception {
        // Arrange – mock a ServerSocket that returns a known local address
        ServerSocket mockSocket = Mockito.mock(ServerSocket.class);
        InetSocketAddress fakeAddress = new InetSocketAddress("127.0.0.1", 12345);
        Mockito.when(mockSocket.getLocalSocketAddress()).thenReturn(fakeAddress);

        // Arrange – mock a ServerRunner (its behaviour is irrelevant for toString)
        ServerRunner mockRunner = Mockito.mock(ServerRunner.class);

        // Act – create the listener with the mocked socket and invoke toString()
        ServerSocketListener listener = new ConcreteServerSocketListener(mockSocket, mockRunner);
        String actual = listener.toString();

        // Assert – the string should be the host and port without a leading slash
        assertEquals("127.0.0.1:12345", actual);
    }
}
