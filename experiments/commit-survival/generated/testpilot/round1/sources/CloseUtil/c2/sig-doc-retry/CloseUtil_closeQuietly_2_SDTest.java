package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import java.io.IOException;
import java.net.Socket;
import static org.mockito.Mockito.*;

public class CloseUtil_closeQuietly_2_SDTest {

    @Test
    public void testCloseQuietly() throws IOException {
        // ----- Normal case: socket closes without exception -----
        Socket normalSocket = mock(Socket.class);
        // invoke the method under test
        CloseUtil.closeQuietly(normalSocket);
        // verify that close() was called exactly once
        verify(normalSocket, times(1)).close();

        // ----- Exceptional case: socket.close() throws IOException -----
        Socket exceptionSocket = mock(Socket.class);
        // make close() throw an IOException
        doThrow(new IOException("simulated IO error")).when(exceptionSocket).close();

        // the method should swallow the exception and not re‑throw it
        CloseUtil.closeQuietly(exceptionSocket);
        // still verify that close() was attempted exactly once
        verify(exceptionSocket, times(1)).close();
    }
}
