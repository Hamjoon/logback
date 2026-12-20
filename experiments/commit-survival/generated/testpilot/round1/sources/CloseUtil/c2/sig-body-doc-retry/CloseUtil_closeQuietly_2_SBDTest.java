package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.IOException;
import java.net.Socket;

public class CloseUtil_closeQuietly_2_SBDTest {

    @Test
    public void testCloseQuietly() {
        // 1. Null socket – should simply return without throwing.
        // Cast null to Socket to avoid ambiguity with the ServerSocket overload.
        CloseUtil.closeQuietly((Socket) null);

        // 2. Normal socket – close() should be invoked exactly once.
        Socket normalSocket = Mockito.mock(Socket.class);
        CloseUtil.closeQuietly(normalSocket);
        Mockito.verify(normalSocket, Mockito.times(1)).close();

        // 3. Socket whose close() throws IOException – the exception must be suppressed.
        Socket exceptionSocket = Mockito.mock(Socket.class);
        // Configure the mock to throw an IOException when close() is called.
        Mockito.doThrow(new IOException("forced")).when(exceptionSocket).close();

        // The call must not propagate the IOException.
        CloseUtil.closeQuietly(exceptionSocket);
        Mockito.verify(exceptionSocket, Mockito.times(1)).close();
    }
}
