package ch.qos.logback.core.net.server;

import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Test that {@link ServerSocketListener#close()} correctly closes the underlying
 * {@link ServerSocket} via {@link ch.qos.logback.core.util.CloseUtil#closeQuietly(java.io.Closeable)}.
 *
 * The original test failed because {@code ServerSocketListener} is abstract.
 * Here we create an anonymous concrete subclass that implements the required
 * abstract method with a no‑op implementation.
 */
public class ServerSocketListener_close_2_SBTest {

    @Test
    public void testClose() throws Exception {
        // Create a concrete instance of the abstract class.
        ServerSocketListener listener = new ServerSocketListener(0) {
            @Override
            protected void handleConnection(Socket socket) throws IOException {
                // No‑op – we only need the instance to test close().
            }
        };

        // Mock the ServerSocket that the listener will try to close.
        ServerSocket mockSocket = Mockito.mock(ServerSocket.class);

        // Inject the mock into the listener via reflection (the field is package‑private).
        Field serverSocketField = ServerSocketListener.class.getDeclaredField("serverSocket");
        serverSocketField.setAccessible(true);
        serverSocketField.set(listener, mockSocket);

        // Invoke the method under test.
        listener.close();

        // Verify that CloseUtil.closeQuietly ultimately called close() on the socket.
        Mockito.verify(mockSocket).close();
    }
}
