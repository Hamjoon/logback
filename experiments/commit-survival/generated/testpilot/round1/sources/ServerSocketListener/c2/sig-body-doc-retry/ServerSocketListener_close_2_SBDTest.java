package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.ServerSocket;

import static org.mockito.Mockito.times;

/**
 * Tests for {@link ServerSocketListener#close()}.
 */
public class ServerSocketListener_close_2_SBDTest {

    @Test
    public void testClose() throws Exception {
        // Arrange: create a mock of the abstract class that calls real methods,
        // then inject a mocked ServerSocket into the private field.
        ServerSocketListener listener = Mockito.mock(ServerSocketListener.class, Mockito.CALLS_REAL_METHODS);
        ServerSocket mockSocket = Mockito.mock(ServerSocket.class);

        Field serverSocketField = ServerSocketListener.class.getDeclaredField("serverSocket");
        serverSocketField.setAccessible(true);
        serverSocketField.set(listener, mockSocket);

        // Act & Assert: verify that CloseUtil.closeQuietly is invoked with the mocked socket
        try (MockedStatic<CloseUtil> mockedCloseUtil = Mockito.mockStatic(CloseUtil.class)) {
            listener.close();
            mockedCloseUtil.verify(() -> CloseUtil.closeQuietly(mockSocket), times(1));
        }
    }
}
