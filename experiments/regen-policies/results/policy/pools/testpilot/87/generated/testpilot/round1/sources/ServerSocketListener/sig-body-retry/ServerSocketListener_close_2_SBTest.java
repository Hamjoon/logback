package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import java.io.IOException;
import java.lang.reflect.Field;
import java.net.ServerSocket;
import static org.mockito.Mockito.*;
import static org.mockito.Answer.CALLS_REAL_METHODS;

public class ServerSocketListener_close_2_SBTest {

    @Test
    public void testClose() throws Exception {
        // Arrange: create a mock ServerSocket
        ServerSocket mockServerSocket = mock(ServerSocket.class);

        // Create a mock of the abstract ServerSocketListener that calls real methods
        ServerSocketListener listener = mock(ServerSocketListener.class, CALLS_REAL_METHODS);

        // Inject the mock into the private field "serverSocket"
        Field serverSocketField = ServerSocketListener.class.getDeclaredField("serverSocket");
        serverSocketField.setAccessible(true);
        serverSocketField.set(listener, mockServerSocket);

        // Act: invoke close()
        listener.close();

        // Assert: verify that CloseUtil.closeQuietly ultimately called ServerSocket.close()
        verify(mockServerSocket, times(1)).close();
    }
}
