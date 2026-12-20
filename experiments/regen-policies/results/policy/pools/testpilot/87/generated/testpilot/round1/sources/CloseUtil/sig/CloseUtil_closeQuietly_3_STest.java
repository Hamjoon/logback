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
        // -----------------------------------------------------------------
        // 1) Normal case – the ServerSocket closes without throwing.
        // -----------------------------------------------------------------
        ServerSocket normalSocket = Mockito.mock(ServerSocket.class);
        // invoke the method under test
        CloseUtil.closeQuietly(normalSocket);
        // verify that close() was indeed called once
        Mockito.verify(normalSocket, Mockito.times(1)).close();

        // -----------------------------------------------------------------
        // 2) Exceptional case – close() throws an IOException which must be
        //    swallowed by closeQuietly.
        // -----------------------------------------------------------------
        ServerSocket exceptionSocket = Mockito.mock(ServerSocket.class);
        Mockito.doThrow(new IOException("simulated I/O error"))
               .when(exceptionSocket).close();

        // The method should NOT propagate the exception.
        CloseUtil.closeQuietly(exceptionSocket);

        // Verify that close() was still invoked exactly once.
        Mockito.verify(exceptionSocket, Mockito.times(1)).close();
    }
}
