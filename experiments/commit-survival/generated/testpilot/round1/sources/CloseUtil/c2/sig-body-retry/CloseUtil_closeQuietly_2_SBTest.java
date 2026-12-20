package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import java.io.IOException;
import java.net.Socket;
import org.mockito.Mockito;

public class CloseUtil_closeQuietly_2_SBTest {

    @Test
    public void testCloseQuietly() throws Exception {
        // 1. Null socket – should simply return without throwing.
        // Cast null to Socket to avoid ambiguity with the ServerSocket overload.
        CloseUtil.closeQuietly((Socket) null);

        // 2. Normal socket – close() should be invoked exactly once.
        Socket goodSocket = Mockito.mock(Socket.class);
        CloseUtil.closeQuietly(goodSocket);
        Mockito.verify(goodSocket, Mockito.times(1)).close();

        // 3. Socket whose close() throws IOException – the exception must be swallowed.
        Socket badSocket = Mockito.mock(Socket.class);
        Mockito.doThrow(new IOException()).when(badSocket).close();
        CloseUtil.closeQuietly(badSocket);
        // Verify that close() was still called despite the exception.
        Mockito.verify(badSocket, Mockito.times(1)).close();
    }
}
