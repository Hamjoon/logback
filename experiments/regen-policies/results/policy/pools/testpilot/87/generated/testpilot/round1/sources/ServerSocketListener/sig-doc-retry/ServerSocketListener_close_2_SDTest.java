package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.ServerSocket;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ServerSocketListener_close_2_SDTest {

    @Test
    public void testClose() throws Exception {
        // Arrange: create a mock ServerSocket and inject it into a fresh listener
        ServerSocket mockSocket = Mockito.mock(ServerSocket.class);

        // ServerSocketListener is abstract, so we create an anonymous concrete subclass for the test.
        ServerSocketListener listener = new ServerSocketListener(0) {
            // The abstract run() method (or any other abstract methods) are given a no‑op implementation.
            @Override
            public void run() {
                // No‑op – we only need the object to exist for the close() test.
            }
        };

        // Use reflection to replace the internal ServerSocket with our mock
        Field serverSocketField = ServerSocketListener.class.getDeclaredField("serverSocket");
        serverSocketField.setAccessible(true);
        serverSocketField.set(listener, mockSocket);

        // Also obtain the private 'closed' flag for later verification
        Field closedField = ServerSocketListener.class.getDeclaredField("closed");
        closedField.setAccessible(true);
        assertFalse("Listener should start in an open state", (Boolean) closedField.get(listener));

        // Act: invoke the method under test
        listener.close();

        // Assert: the mock ServerSocket's close() method must have been called exactly once
        Mockito.verify(mockSocket, Mockito.times(1)).close();

        // Assert: the internal 'closed' flag must now be true
        assertTrue("Listener should be marked as closed after close()", (Boolean) closedField.get(listener));
    }
}
