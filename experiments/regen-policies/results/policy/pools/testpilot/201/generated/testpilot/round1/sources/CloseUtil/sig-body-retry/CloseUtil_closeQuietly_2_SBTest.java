package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import java.io.IOException;
import java.net.Socket;
import org.mockito.Mockito;

public class CloseUtil_closeQuietly_2_SBTest {

    @Test
    public void testCloseQuietly() {
        // 1. Null socket – should simply return without throwing.
        // Cast null to Socket to avoid ambiguity with the ServerSocket overload.
        CloseUtil.closeQuietly((Socket) null);

        // 2. Socket whose close() throws IOException – the exception must be swallowed.
        Socket throwingSocket = Mockito.mock(Socket.class);
        Mockito.doThrow(new IOException()).when(throwingSocket).close();
        CloseUtil.closeQuietly(throwingSocket);
        // verify that close() was indeed invoked once.
        Mockito.verify(throwingSocket, Mockito.times(1)).close();

        // 3. Normal socket – close() should be called and no exception propagated.
        Socket normalSocket = Mockito.mock(Socket.class);
        CloseUtil.closeQuietly(normalSocket);
        // verify that close() was called once.
        Mockito.verify(normalSocket, Mockito.times(1)).close();
    }
}
