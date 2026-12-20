package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.ServerSocketListener;
import ch.qos.logback.core.net.server.ServerRunner;
import org.junit.Test;
import static org.junit.Assert.*;
import java.net.ServerSocket;
import org.mockito.Mockito;

/**
 * Tests the {@link ServerSocketListener#close()} method.
 */
public class ServerSocketListener_close_2_SDTest {

    @Test
    public void testClose() throws Exception {
        // Create a real ServerSocket bound to an arbitrary free port.
        ServerSocket serverSocket = new ServerSocket(0);
        assertFalse("ServerSocket should be open before close()", serverSocket.isClosed());

        // Mock the ServerRunner – its behaviour is irrelevant for this test.
        ServerRunner mockRunner = Mockito.mock(ServerRunner.class);

        // Construct the listener with the real socket and the mocked runner.
        // ServerSocketListener is abstract, so we provide an anonymous concrete subclass.
        ServerSocketListener listener = new ServerSocketListener(serverSocket, mockRunner) {
            @Override
            public void run() {
                // No‑op implementation for the abstract method.
            }
        };

        // Invoke the method under test.
        listener.close();

        // After close() the underlying ServerSocket must be closed.
        assertTrue("ServerSocket should be closed after close()", serverSocket.isClosed());
    }
}
