package ch.qos.logback.core.net.server;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.net.server.ServerSocketListener;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.net.ServerSocket;
import java.lang.reflect.Field;

/**
 * Tests the {@link ServerSocketListener#close()} method.
 *
 * The test creates a {@link ServerSocketListener} instance (as a Mockito mock that
 * calls real methods), injects a mocked {@link ServerSocket} into the private
 * {@code serverSocket} field and then invokes {@code close()}.  The expectation
 * is that the listener delegates the close operation to the underlying
 * {@code ServerSocket}.
 */
public class ServerSocketListener_close_2_STest {

    @Test
    public void testClose() throws Exception {
        // Create a mock of the abstract class that calls real methods.
        ServerSocketListener listener = Mockito.mock(ServerSocketListener.class, Mockito.CALLS_REAL_METHODS);

        // Mock the ServerSocket that the listener is supposed to close.
        ServerSocket mockSocket = Mockito.mock(ServerSocket.class);

        // Inject the mock into the private field "serverSocket".
        Field socketField = ServerSocketListener.class.getDeclaredField("serverSocket");
        socketField.setAccessible(true);
        socketField.set(listener, mockSocket);

        // Call the method under test.
        listener.close();

        // Verify that the listener attempted to close the underlying socket.
        Mockito.verify(mockSocket, Mockito.times(1)).close();
    }
}
