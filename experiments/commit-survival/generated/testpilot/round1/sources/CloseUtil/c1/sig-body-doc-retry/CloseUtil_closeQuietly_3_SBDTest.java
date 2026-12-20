package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import java.io.IOException;
import java.net.ServerSocket;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

public class CloseUtil_closeQuietly_3_SBDTest {

    @Test
    public void testCloseQuietly() throws Exception {
        // 1. Normal close – verify that close() is invoked once and no exception is thrown.
        ServerSocket normalSocket = Mockito.mock(ServerSocket.class);
        CloseUtil.closeQuietly(normalSocket);
        Mockito.verify(normalSocket, Mockito.times(1)).close();

        // 2. IOException during close – the method should suppress the exception.
        ServerSocket exceptionSocket = Mockito.mock(ServerSocket.class);
        Mockito.doThrow(new IOException("simulated IO error")).when(exceptionSocket).close();
        // No exception should escape this call.
        CloseUtil.closeQuietly(exceptionSocket);
        Mockito.verify(exceptionSocket, Mockito.times(1)).close();

        // 3. Null argument – should be a no‑op and not throw.
        // Cast null to ServerSocket to disambiguate the overloaded method.
        CloseUtil.closeQuietly((ServerSocket) null);
    }
}
