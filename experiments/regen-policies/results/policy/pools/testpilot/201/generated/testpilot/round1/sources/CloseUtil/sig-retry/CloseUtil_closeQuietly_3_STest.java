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
public class CloseUtil_closeQuietly_3_STest {

    @Test
    public void testCloseQuietly() throws Exception {
        // 1. Verify that a normal ServerSocket is closed without exception.
        ServerSocket normalSocket = Mockito.mock(ServerSocket.class);
        // No stubbing – close() will do nothing.
        CloseUtil.closeQuietly(normalSocket);
        // Ensure close() was indeed invoked.
        Mockito.verify(normalSocket, Mockito.times(1)).close();

        // 2. Verify that an IOException thrown by close() is swallowed.
        ServerSocket throwingSocket = Mockito.mock(ServerSocket.class);
        Mockito.doThrow(new IOException("simulated IO error"))
               .when(throwingSocket).close();

        // The method should not propagate the exception.
        try {
            CloseUtil.closeQuietly(throwingSocket);
        } catch (Exception e) {
            fail("closeQuietly should swallow IOException, but threw: " + e);
        }
        // Still verify that close() was called.
        Mockito.verify(throwingSocket, Mockito.times(1)).close();

        // 3. Verify that passing null does nothing and does not throw.
        try {
            CloseUtil.closeQuietly((ServerSocket) null);
        } catch (Exception e) {
            fail("closeQuietly should handle null without throwing, but threw: " + e);
        }
    }
}
