package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.ServerSocket;

import static org.junit.Assert.assertNull;

/**
 * Tests the {@link ServerSocketListener#close()} method.
 */
public class ServerSocketListener_close_2_STest {

    @Test
    public void testClose() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a mock ServerSocket and inject it into a listener
        // -----------------------------------------------------------------
        ServerSocket mockSocket = Mockito.mock(ServerSocket.class);

        // Create a mock of ServerSocketListener that calls real methods.
        // This avoids executing any constructor logic.
        ServerSocketListener listener = Mockito.mock(ServerSocketListener.class, Mockito.CALLS_REAL_METHODS);

        // The ServerSocket field inside ServerSocketListener is private; set it via reflection.
        Field socketField = ServerSocketListener.class.getDeclaredField("serverSocket");
        socketField.setAccessible(true);
        socketField.set(listener, mockSocket);

        // ---------------------------------------------------------------
        // Act – invoke close() while mocking the static CloseUtil method
        // ---------------------------------------------------------------
        try (MockedStatic<CloseUtil> mockedCloseUtil = Mockito.mockStatic(CloseUtil.class)) {
            listener.close();

            // Verify that CloseUtil.closeQuietly was called exactly once with the mock socket.
            mockedCloseUtil.verify(() -> CloseUtil.closeQuietly(mockSocket), Mockito.times(1));
        }

        // ---------------------------------------------------------------
        // Assert – the internal reference to the socket should be cleared
        // ---------------------------------------------------------------
        Object afterClose = socketField.get(listener);
        assertNull("Server socket reference should be cleared after close()", afterClose);
    }
}
