package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.ServerSocketListener;
import ch.qos.logback.core.net.server.ServerRunner;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.net.ServerSocket;
import javax.net.ServerSocketFactory;

/**
 * Tests the {@link ServerSocketListener#close()} method.
 */
public class ServerSocketListener_close_2_STest {

    @Test
    public void testClose() throws Exception {
        // Mock the ServerSocket that the listener will use.
        ServerSocket mockSocket = Mockito.mock(ServerSocket.class);

        // Mock a ServerRunner – it is required by the constructor but not used in this test.
        ServerRunner mockRunner = Mockito.mock(ServerRunner.class);

        // Provide a ServerSocketFactory that always returns the mocked ServerSocket.
        ServerSocketFactory factory = new ServerSocketFactory() {
            @Override
            public ServerSocket createServerSocket(int port) throws IOException {
                return mockSocket;
            }

            @Override
            public ServerSocket createServerSocket(int port, int backlog) throws IOException {
                return mockSocket;
            }

            @Override
            public ServerSocket createServerSocket(int port, int backlog, java.net.InetAddress ifAddress) throws IOException {
                return mockSocket;
            }
        };

        // Create a concrete instance of the abstract ServerSocketListener.
        ServerSocketListener listener = new ServerSocketListener(0, factory, mockRunner) {
            @Override
            public void run() {
                // No‑op implementation for the abstract run method.
            }
        };

        // Invoke the method under test.
        listener.close();

        // Verify that the listener attempted to close the underlying ServerSocket exactly once.
        Mockito.verify(mockSocket, Mockito.times(1)).close();
    }
}
