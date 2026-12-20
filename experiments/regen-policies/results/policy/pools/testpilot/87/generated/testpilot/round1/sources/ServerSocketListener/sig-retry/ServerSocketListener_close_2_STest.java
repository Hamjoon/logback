package ch.qos.logback.core.net.server;

import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.ServerSocket;
import java.net.Socket;

import static org.junit.Assert.*;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/**
 * Tests for {@link ServerSocketListener#close()}.
 */
public class ServerSocketListener_close_2_STest {

    @Test
    public void testClose() throws Exception {
        // Create a concrete listener (ServerSocketListener is abstract) on an arbitrary (ephemeral) port.
        ServerSocketListener listener = new ServerSocketListener(0) {
            @Override
            protected void acceptConnection(Socket socket) {
                // No‑op implementation – we only need the listener to be instantiable for the test.
            }
        };

        // Replace the internal ServerSocket with a mock so we can verify the close call.
        Field serverSocketField = ServerSocketListener.class.getDeclaredField("serverSocket");
        serverSocketField.setAccessible(true);
        ServerSocket mockSocket = Mockito.mock(ServerSocket.class);
        serverSocketField.set(listener, mockSocket);

        // Invoke the method under test.
        listener.close();

        // Verify that the mock ServerSocket's close method was called exactly once.
        verify(mockSocket, times(1)).close();

        // Calling close a second time should be safe and must not attempt to close again.
        listener.close();
        verify(mockSocket, times(1)).close(); // still only one invocation
    }
}
