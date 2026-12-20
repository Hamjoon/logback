package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.io.IOException;
import java.net.ServerSocket;

/**
 * Tests for {@link CloseUtil#closeQuietly(ServerSocket)}.
 * The single test method verifies three behaviours:
 * <ul>
 *   <li>Calling the method with {@code null} does nothing and does not throw.</li>
 *   <li>If {@code ServerSocket#close()} succeeds, the method simply returns.</li>
 *   <li>If {@code ServerSocket#close()} throws an {@link IOException},
 *       the exception is swallowed (no propagation).</li>
 * </ul>
 */
public class CloseUtil_closeQuietly_3_SBTest {

    @Test
    public void testCloseQuietly() {
        // 1. Null argument – should be a no‑op and not throw.
        try {
            CloseUtil.closeQuietly(null);
        } catch (Exception e) {
            fail("closeQuietly(null) should not throw, but threw: " + e);
        }

        // 2. Normal close – verify that close() is invoked exactly once.
        ServerSocket normalSocket = Mockito.mock(ServerSocket.class);
        CloseUtil.closeQuietly(normalSocket);
        Mockito.verify(normalSocket, Mockito.times(1)).close();

        // 3. IOException during close – the exception must be swallowed.
        ServerSocket faultySocket = Mockito.mock(ServerSocket.class);
        try {
            Mockito.doThrow(new IOException("simulated IO error"))
                   .when(faultySocket).close();
        } catch (IOException ignored) {
            // Mockito.doThrow does not actually throw here.
        }

        // The method under test should not propagate the IOException.
        try {
            CloseUtil.closeQuietly(faultySocket);
        } catch (Exception e) {
            fail("closeQuietly should swallow IOException, but threw: " + e);
        }

        // Verify that close() was still called on the faulty socket.
        Mockito.verify(faultySocket, Mockito.times(1)).close();
    }
}
