package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.ServerSocket;

import static org.junit.Assert.*;

public class ServerSocketListener_close_2_SBTest {

    @Test
    public void testClose() throws Exception {
        // Arrange: create a mock ServerSocket
        ServerSocket mockSocket = Mockito.mock(ServerSocket.class);

        // Create a mock of the abstract class that calls real methods for concrete ones.
        // This allows us to invoke the real close() implementation while avoiding the need
        // to provide implementations for the abstract members.
        ServerSocketListener listener = Mockito.mock(ServerSocketListener.class, Mockito.CALLS_REAL_METHODS);

        // Inject the mocked ServerSocket into the private field of the listener instance.
        Field serverSocketField = ServerSocketListener.class.getDeclaredField("serverSocket");
        serverSocketField.setAccessible(true);
        serverSocketField.set(listener, mockSocket);

        // Act & Assert: verify that CloseUtil.closeQuietly is invoked with the mock socket.
        try (MockedStatic<CloseUtil> mockedCloseUtil = Mockito.mockStatic(CloseUtil.class)) {
            listener.close();
            mockedCloseUtil.verify(() -> CloseUtil.closeQuietly(mockSocket));
        }
    }
}
