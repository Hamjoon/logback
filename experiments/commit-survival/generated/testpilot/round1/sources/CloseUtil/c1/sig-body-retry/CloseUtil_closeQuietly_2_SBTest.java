package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.IOException;
import java.net.Socket;

/**
 * Tests for {@link CloseUtil#closeQuietly(Socket)}.
 */
public class CloseUtil_closeQuietly_2_SBTest {

    @Test
    public void testCloseQuietly() {
        // 1. Null socket – should simply return without throwing.
        // Cast null to Socket to avoid ambiguity with the ServerSocket overload.
        CloseUtil.closeQuietly((Socket) null);

        // 2. Normal socket – close() should be invoked exactly once.
        Socket goodSocket = Mockito.mock(Socket.class);
        CloseUtil.closeQuietly(goodSocket);
        Mockito.verify(goodSocket, Mockito.times(1)).close();

        // 3. Socket whose close() throws IOException – the exception must be swallowed.
        Socket badSocket = Mockito.mock(Socket.class);
        Mockito.doThrow(new IOException("simulated IO error")).when(badSocket).close();

        // The method must not propagate the exception.
        try {
            CloseUtil.closeQuietly(badSocket);
        } catch (Exception e) {
            fail("closeQuietly should swallow IOException, but it propagated: " + e);
        }

        // Verify that close() was still called once despite the exception.
        Mockito.verify(badSocket, Mockito.times(1)).close();
    }
}
