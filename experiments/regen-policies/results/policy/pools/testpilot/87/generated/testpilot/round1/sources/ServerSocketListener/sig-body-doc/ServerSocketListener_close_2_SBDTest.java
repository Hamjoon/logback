package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import java.lang.reflect.Field;
import java.net.ServerSocket;
import static org.mockito.Mockito.*;

public class ServerSocketListener_close_2_SBDTest {

    @Test
    public void testClose() throws Exception {
        // Create a real ServerSocketListener (it does not need to be started)
        ServerSocketListener listener = new ServerSocketListener();

        // Mock a ServerSocket and inject it into the listener via reflection
        ServerSocket mockSocket = mock(ServerSocket.class);
        Field socketField = ServerSocketListener.class.getDeclaredField("serverSocket");
        socketField.setAccessible(true);
        socketField.set(listener, mockSocket);

        // Call the method under test
        listener.close();

        // Verify that CloseUtil.closeQuietly eventually called close() on the mock socket
        verify(mockSocket, times(1)).close();

        // Optionally, ensure that no other interactions happened
        verifyNoMoreInteractions(mockSocket);
    }
}
