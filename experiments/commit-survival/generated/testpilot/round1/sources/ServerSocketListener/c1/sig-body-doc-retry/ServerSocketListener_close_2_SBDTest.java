package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.net.ServerSocket;

import static org.mockito.Mockito.verifyNoMoreInteractions;

/**
 * Tests the {@link ServerSocketListener#close()} method.
 * The test verifies that {@link CloseUtil#closeQuietly(java.io.Closeable)} is invoked
 * with the listener's internal {@code ServerSocket} instance.
 */
public class ServerSocketListener_close_2_SBDTest {

    @Test
    public void testClose() throws Exception {
        // ----- arrange -------------------------------------------------------
        // Mock the ServerSocket that the listener will hold.
        ServerSocket mockSocket = Mockito.mock(ServerSocket.class);

        // Create a concrete (anonymous) implementation of the abstract
        // ServerSocketListener. The abstract methods are overridden with no‑op
        // implementations because they are irrelevant for this test.
        ServerSocketListener listener = new ServerSocketListener(mockSocket, null) {
            @Override
            public void run() {
                // no‑op for test
            }
        };

        // Mock the static CloseUtil class so we can verify the static call.
        try (MockedStatic<CloseUtil> mockedCloseUtil = Mockito.mockStatic(CloseUtil.class)) {
            // ----- act ---------------------------------------------------------
            listener.close();

            // ----- assert ------------------------------------------------------
            // Verify that CloseUtil.closeQuietly was called exactly once with the mock socket.
            mockedCloseUtil.verify(() -> CloseUtil.closeQuietly(mockSocket));

            // Ensure no other static interactions occurred.
            mockedCloseUtil.verifyNoMoreInteractions();
        }

        // The listener should not attempt any further interactions with the socket
        // after close() has been called.
        verifyNoMoreInteractions(mockSocket);
    }
}
