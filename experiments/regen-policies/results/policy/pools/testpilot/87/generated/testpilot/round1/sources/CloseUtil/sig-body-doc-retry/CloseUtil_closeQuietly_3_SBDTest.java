package ch.qos.logback.core.util;

import java.io.IOException;
import java.net.ServerSocket;

import org.junit.Test;
import static org.junit.Assert.*;

import org.mockito.Mockito;

/**
 * Tests for {@link CloseUtil#closeQuietly(ServerSocket)}.
 */
public class CloseUtil_closeQuietly_3_SBDTest {

    @Test
    public void testCloseQuietly() throws Exception {
        // 1. Null argument – should be a no‑op and not throw.
        try {
            // Cast null to ServerSocket to avoid ambiguity with the overload that takes a Socket.
            CloseUtil.closeQuietly((ServerSocket) null);
        } catch (Exception e) {
            fail("closeQuietly(null) should not throw, but threw: " + e);
        }

        // 2. ServerSocket whose close() throws IOException – the exception must be suppressed.
        ServerSocket throwingSocket = Mockito.mock(ServerSocket.class);
        Mockito.doThrow(new IOException("simulated IO error"))
               .when(throwingSocket).close();

        try {
            CloseUtil.closeQuietly(throwingSocket);
        } catch (Exception e) {
            fail("closeQuietly should suppress IOException, but threw: " + e);
        }
        // Verify that close() was indeed invoked.
        Mockito.verify(throwingSocket, Mockito.times(1)).close();

        // 3. Normal ServerSocket – close() succeeds and is called exactly once.
        ServerSocket normalSocket = Mockito.mock(ServerSocket.class);
        // No exception is configured; close() will be a no‑op.

        try {
            CloseUtil.closeQuietly(normalSocket);
        } catch (Exception e) {
            fail("closeQuietly on a normal socket should not throw, but threw: " + e);
        }
        Mockito.verify(normalSocket, Mockito.times(1)).close();
    }
}
