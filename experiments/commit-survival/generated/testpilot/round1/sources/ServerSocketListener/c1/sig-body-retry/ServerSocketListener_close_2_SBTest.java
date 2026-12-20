package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Fixed test for {@link ServerSocketListener#close()}.
 *
 * <p>The original test failed because {@code ServerSocketListener} is abstract and
 * cannot be instantiated directly.  This version introduces a minimal concrete
 * subclass that implements the required abstract method(s) so that an instance can
 * be created and the {@code close()} logic exercised.</p>
 */
public class ServerSocketListener_close_2_SBTest {

    /**
     * Minimal concrete implementation of the abstract {@link ServerSocketListener}
     * used only for testing the {@code close()} method.
     */
    private static class TestServerSocketListener extends ServerSocketListener {

        TestServerSocketListener(int port) {
            super(port);
        }

        /**
         * The abstract method in {@code ServerSocketListener} that must be provided.
         * For the purpose of this test it does nothing.
         */
        @Override
        protected void acceptConnection(Socket socket) {
            // No‑op – the test does not need real connection handling.
        }
    }

    @Test
    public void testClose() throws Exception {
        // Create a listener instance (port value is irrelevant for this test)
        ServerSocketListener listener = new TestServerSocketListener(0);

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
