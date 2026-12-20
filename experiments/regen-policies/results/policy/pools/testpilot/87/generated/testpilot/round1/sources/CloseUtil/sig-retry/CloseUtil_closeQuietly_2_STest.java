package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.io.IOException;
import java.net.Socket;

/**
 * Tests for {@link CloseUtil#closeQuietly(Socket)}.
 */
public class CloseUtil_closeQuietly_2_STest {

    @Test
    public void testCloseQuietly() throws Exception {
        // 1️⃣ Normal close – the socket should be closed exactly once and no exception is thrown.
        Socket normalSocket = Mockito.mock(Socket.class);
        // No stubbing for close(): it will do nothing.
        CloseUtil.closeQuietly(normalSocket);
        Mockito.verify(normalSocket, Mockito.times(1)).close();

        // 2️⃣ Exceptional close – the socket throws IOException, which must be swallowed.
        Socket exceptionSocket = Mockito.mock(Socket.class);
        Mockito.doThrow(new IOException("simulated IO failure")).when(exceptionSocket).close();

        // The method must not propagate the exception.
        try {
            CloseUtil.closeQuietly(exceptionSocket);
        } catch (Throwable t) {
            fail("closeQuietly should swallow IOException, but threw: " + t);
        }

        // Verify that close() was still invoked exactly once.
        Mockito.verify(exceptionSocket, Mockito.times(1)).close();

        // 3️⃣ Null socket – passing null must be a no‑op and must not throw.
        try {
            // Cast null to Socket to disambiguate the overloaded method.
            CloseUtil.closeQuietly((Socket) null);
        } catch (Throwable t) {
            fail("closeQuietly should handle null without throwing, but threw: " + t);
        }

        // If we reach this point, all expectations are satisfied.
        assertThat("All closeQuietly scenarios executed without unexpected exceptions", true, is(true));
    }
}
