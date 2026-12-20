package ch.qos.logback.core.net.server;

// Use this package and copy the imports your test needs.
import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.ServerSocket;

/**
 * Tests the {@link ServerSocketListener#close()} method.
 * The method should delegate to {@link CloseUtil#closeQuietly(java.io.Closeable)} with the
 * internal {@code serverSocket} instance.
 */
public class ServerSocketListener_close_2_SBDTest {

    @Test
    public void testClose() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock the ServerSocket that the listener will try to close
        ServerSocket mockSocket = Mockito.mock(ServerSocket.class);

        // create a listener instance (use a mock that calls real methods)
        ServerSocketListener listener = Mockito.mock(ServerSocketListener.class, Mockito.CALLS_REAL_METHODS);

        // inject the mock into the private field "serverSocket"
        Field serverSocketField = ServerSocketListener.class.getDeclaredField("serverSocket");
        serverSocketField.setAccessible(true);
        serverSocketField.set(listener, mockSocket);

        // mock the static CloseUtil class so we can verify the call
        try (MockedStatic<CloseUtil> mockedCloseUtil = Mockito.mockStatic(CloseUtil.class)) {

            // ----- act ---------------------------------------------------------
            listener.close();

            // ----- assert ------------------------------------------------------
            // verify that CloseUtil.closeQuietly was invoked exactly once with the mock socket
            mockedCloseUtil.verify(() -> CloseUtil.closeQuietly(mockSocket));
        }
    }
}
