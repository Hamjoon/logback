package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.ServerSocket;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ServerSocketListener_toString_3_STest {

    @Test
    public void testToString() throws Exception {
        // Arrange: create a mock ServerSocket that reports a known local port
        ServerSocket mockSocket = Mockito.mock(ServerSocket.class);
        Mockito.when(mockSocket.getLocalPort()).thenReturn(12345);

        // Create the listener instance using the no‑arg constructor
        ServerSocketListener listener = new ServerSocketListener();

        // Inject the mock ServerSocket into the listener via reflection
        Field socketField = ServerSocketListener.class.getDeclaredField("serverSocket");
        socketField.setAccessible(true);
        socketField.set(listener, mockSocket);

        // Act: obtain the string representation
        String result = listener.toString();

        // Assert: the result should contain the class name and the mocked port number
        assertThat(result, allOf(
                startsWith(ServerSocketListener.class.getSimpleName()),
                containsString("12345")
        ));
    }
}
