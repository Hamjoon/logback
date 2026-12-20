package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.net.ServerSocket;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ServerSocketListener_close_2_SBTest {

    @Test
    public void testClose() throws Exception {
        // Arrange: create a mock ServerSocket and inject it into a fresh listener instance
        ServerSocket mockSocket = Mockito.mock(ServerSocket.class);
        ServerSocketListener listener = new ServerSocketListener();

        Field serverSocketField = ServerSocketListener.class.getDeclaredField("serverSocket");
        serverSocketField.setAccessible(true);
        serverSocketField.set(listener, mockSocket);

        // Act & Assert: verify that CloseUtil.closeQuietly is invoked with the mock socket
        try (MockedStatic<CloseUtil> mockedCloseUtil = Mockito.mockStatic(CloseUtil.class)) {
            listener.close();
            mockedCloseUtil.verify(() -> CloseUtil.closeQuietly(mockSocket));
        }
    }
}
