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
        // Create a listener instance (port value is irrelevant for this test)
        ServerSocketListener listener = new ServerSocketListener(0);

        // Mock the ServerSocket that the listener will try to close
        ServerSocket mockSocket = Mockito.mock(ServerSocket.class);

        // Inject the mock into the private 'serverSocket' field of the listener
        Field socketField = ServerSocketListener.class.getDeclaredField("serverSocket");
        socketField.setAccessible(true);
        socketField.set(listener, mockSocket);

        // Mock the static CloseUtil.closeQuietly method and verify it is called with the mock socket
        try (MockedStatic<CloseUtil> mockedCloseUtil = Mockito.mockStatic(CloseUtil.class)) {
            // Invoke the method under test
            listener.close();

            // Verify that CloseUtil.closeQuietly was called exactly once with the mock socket
            mockedCloseUtil.verify(() -> CloseUtil.closeQuietly(mockSocket));
        }
    }
}
