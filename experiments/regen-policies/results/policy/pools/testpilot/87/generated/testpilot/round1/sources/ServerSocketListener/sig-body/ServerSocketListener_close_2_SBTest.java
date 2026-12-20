package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import java.io.IOException;
import java.lang.reflect.Field;
import java.net.ServerSocket;
import static org.mockito.Mockito.*;

public class ServerSocketListener_close_2_SBTest {

    @Test
    public void testClose() throws Exception {
        // Arrange: create a mock ServerSocket
        ServerSocket mockServerSocket = mock(ServerSocket.class);

        // Create the listener instance (using the no‑arg constructor)
        ServerSocketListener listener = new ServerSocketListener();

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
