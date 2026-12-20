package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.ServerSocket;

/**
 * Tests the {@link ServerSocketListener#close()} method.
 */
public class ServerSocketListener_close_2_SDTest {

    @Test
    public void testClose() throws Exception {
        // Create a mock ServerSocket that we can verify interactions on.
        ServerSocket mockSocket = Mockito.mock(ServerSocket.class);

        // ServerSocketListener is a concrete class; we can instantiate it directly.
        // If the class were abstract we could create an anonymous subclass, but the
        // current Logback implementation provides a public no‑arg constructor.
        ServerSocketListener listener = new ServerSocketListener();

        // Inject the mock ServerSocket into the listener via reflection.
        Field socketField = ServerSocketListener.class.getDeclaredField("serverSocket");
        socketField.setAccessible(true);
        socketField.set(listener, mockSocket);

        // Invoke the method under test.
        listener.close();

        // Verify that the listener attempted to close the underlying ServerSocket.
        Mockito.verify(mockSocket).close();

        // Additionally, ensure that the listener clears its reference to the socket
        // (i.e., the field is set to null after close). This guards against
        // accidental reuse after the listener has been shut down.
        Object afterClose = socketField.get(listener);
        assert afterClose == null : "serverSocket field should be null after close()";
    }
}
