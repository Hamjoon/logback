package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.IOException;
import java.net.ServerSocket;

/**
 * Tests for {@link CloseUtil#closeQuietly(ServerSocket)}.
 */
public class CloseUtil_closeQuietly_3_SBDTest {

    @Test
    public void testCloseQuietly() throws Exception {
        // 1. Null argument – should be a no‑op and not throw.
        // Cast null to ServerSocket to avoid ambiguity with the overload that accepts Socket.
        CloseUtil.closeQuietly((ServerSocket) null);

        // 2. Normal close – verify that close() is invoked.
        ServerSocket normalSocket = Mockito.mock(ServerSocket.class);
        CloseUtil.closeQuietly(normalSocket);
        Mockito.verify(normalSocket, Mockito.times(1)).close();

        // 3. IOException during close – the exception must be suppressed.
        ServerSocket exceptionSocket = Mockito.mock(ServerSocket.class);
        Mockito.doThrow(new IOException("forced")).when(exceptionSocket).close();

        // Should not propagate the IOException.
        CloseUtil.closeQuietly(exceptionSocket);
        // Verify that close() was still called exactly once.
        Mockito.verify(exceptionSocket, Mockito.times(1)).close();
    }
}
