package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import java.lang.reflect.Field;
import java.net.ServerSocket;
import static org.mockito.Mockito.*;
import static org.mockito.Answers.CALLS_REAL_METHODS;

public class ServerSocketListener_close_2_SBDTest {

    @Test
    public void testClose() throws Exception {
        // Create a mock of the abstract ServerSocketListener that delegates to real methods
        ServerSocketListener listener = mock(ServerSocketListener.class, CALLS_REAL_METHODS);

        // Mock a ServerSocket and inject it into the listener via reflection
        ServerSocket mockSocket = mock(ServerSocket.class);
        Field socketField = ServerSocketListener.class.getDeclaredField("serverSocket");
        socketField.setAccessible(true);
        socketField.set(listener, mockSocket);

        // Invoke the method under test
        listener.close();

        // Verify that CloseUtil.closeQuietly eventually called close() on the mock socket
        verify(mockSocket, times(1)).close();

        // Ensure that no other interactions happened with the mock socket
        verifyNoMoreInteractions(mockSocket);
    }
}
