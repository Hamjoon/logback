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
        // 1. Passing a null ServerSocket must not throw any exception.
        // Cast null to ServerSocket to avoid ambiguity with the overload that accepts Socket.
        CloseUtil.closeQuietly((ServerSocket) null);

        // 2. When the ServerSocket throws an IOException on close,
        //    closeQuietly must swallow the exception and still invoke close().
        ServerSocket mockSocket = Mockito.mock(ServerSocket.class);
        Mockito.doThrow(new IOException("simulated close failure"))
               .when(mockSocket).close();

        // The method should not propagate the IOException.
        CloseUtil.closeQuietly(mockSocket);

        // Verify that close() was indeed called exactly once.
        Mockito.verify(mockSocket, Mockito.times(1)).close();
    }
}
