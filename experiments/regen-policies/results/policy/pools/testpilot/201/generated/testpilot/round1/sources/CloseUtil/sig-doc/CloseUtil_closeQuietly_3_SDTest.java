package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import java.io.IOException;
import java.net.ServerSocket;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CloseUtil#closeQuietly(ServerSocket)}.
 */
public class CloseUtil_closeQuietly_3_SDTest {

    @Test
    public void testCloseQuietly() throws Exception {
        // -----------------------------------------------------------------
        // 1. Normal close – the socket should be closed without any exception.
        // -----------------------------------------------------------------
        ServerSocket normalSocket = Mockito.mock(ServerSocket.class);
        // By default Mockito does nothing on void methods, but we make it explicit.
        Mockito.doNothing().when(normalSocket).close();

        // No exception should be thrown.
        CloseUtil.closeQuietly(normalSocket);

        // Verify that close() was indeed invoked exactly once.
        Mockito.verify(normalSocket, Mockito.times(1)).close();

        // -----------------------------------------------------------------
        // 2. Exceptional close – an IOException should be suppressed.
        // -----------------------------------------------------------------
        ServerSocket exceptionSocket = Mockito.mock(ServerSocket.class);
        Mockito.doThrow(new IOException("simulated failure")).when(exceptionSocket).close();

        // The method must swallow the IOException; the test should not fail.
        try {
            CloseUtil.closeQuietly(exceptionSocket);
        } catch (Exception e) {
            fail("closeQuietly should suppress IOException, but it propagated: " + e);
        }

        // Verify that close() was still called exactly once.
        Mockito.verify(exceptionSocket, Mockito.times(1)).close();
    }
}
