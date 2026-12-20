package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.IOException;
import java.net.ServerSocket;
import org.mockito.Mockito;

/**
 * Tests for {@link CloseUtil#closeQuietly(ServerSocket)}.
 */
public class CloseUtil_closeQuietly_3_SDTest {

    @Test
    public void testCloseQuietly() throws Exception {
        // ----- Normal case: the socket is closed without exception -----
        ServerSocket realSocket = new ServerSocket(0); // bind to an ephemeral port
        assertFalse("Socket should be open before closeQuietly", realSocket.isClosed());

        CloseUtil.closeQuietly(realSocket);
        assertTrue("Socket should be closed after closeQuietly", realSocket.isClosed());

        // ----- Exceptional case: close() throws IOException, which must be suppressed -----
        ServerSocket mockSocket = Mockito.mock(ServerSocket.class);
        Mockito.doThrow(new IOException("simulated IO failure")).when(mockSocket).close();

        // The method must not propagate the IOException
        CloseUtil.closeQuietly(mockSocket);

        // Verify that close() was indeed invoked exactly once
        Mockito.verify(mockSocket, Mockito.times(1)).close();
    }
}
