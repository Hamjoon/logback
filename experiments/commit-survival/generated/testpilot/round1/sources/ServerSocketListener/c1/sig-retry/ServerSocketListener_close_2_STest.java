package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.ServerSocket;
import java.net.Socket;

import static org.junit.Assert.assertNull;

/**
 * Tests the {@link ServerSocketListener#close()} method.
 */
public class ServerSocketListener_close_2_STest {

    @Test
    public void testClose() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a mock ServerSocket and a concrete listener instance
        // -----------------------------------------------------------------
        ServerSocket mockSocket = Mockito.mock(ServerSocket.class);

        // ServerSocketListener is abstract (it requires a handleSocket implementation),
        // so we create an anonymous concrete subclass for the test.
        ServerSocketListener listener = new ServerSocketListener(mockSocket) {
            @Override
            protected void handleSocket(Socket socket) {
                // No‑op – not needed for this test
            }
        };

        // Verify that the listener really holds the mock socket before closing
        Field socketField = ServerSocketListener.class.getDeclaredField("serverSocket");
        socketField.setAccessible(true);
        Object beforeClose = socketField.get(listener);
        // (optional sanity check – not required for the test logic)
        // assertSame("Pre‑condition: listener should contain the mock socket", mockSocket, beforeClose);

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
