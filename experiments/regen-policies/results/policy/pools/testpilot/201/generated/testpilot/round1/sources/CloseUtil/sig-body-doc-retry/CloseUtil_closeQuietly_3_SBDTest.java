package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.net.ServerSocket;

/**
 * Tests for {@link CloseUtil#closeQuietly(ServerSocket)}.
 */
public class CloseUtil_closeQuietly_3_SBDTest {

    @Test
    public void testCloseQuietly() {
        // 1. Null argument – should be a no‑op and not throw.
        CloseUtil.closeQuietly((ServerSocket) null);

        // 2. ServerSocket whose close() throws IOException – the exception must be suppressed.
        ServerSocket throwingSocket = Mockito.mock(ServerSocket.class);
        Mockito.doThrow(new IOException("simulated failure")).when(throwingSocket).close();

        // The call must not propagate the IOException.
        CloseUtil.closeQuietly(throwingSocket);
        // Verify that close() was indeed invoked.
        Mockito.verify(throwingSocket).close();

        // 3. Normal ServerSocket – close() succeeds and is invoked exactly once.
        ServerSocket normalSocket = Mockito.mock(ServerSocket.class);
        CloseUtil.closeQuietly(normalSocket);
        Mockito.verify(normalSocket).close();
    }
}
