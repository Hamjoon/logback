package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.io.IOException;
import java.net.Socket;

public class CloseUtil_closeQuietly_2_SBDTest {

    @Test
    public void testCloseQuietly() throws Exception {
        // 1. Null socket – should be a no‑op and not throw.
        // Cast null to Socket to disambiguate the overloaded closeQuietly methods.
        CloseUtil.closeQuietly((Socket) null);

        // 2. Socket whose close() throws IOException – exception must be suppressed.
        Socket throwingSocket = Mockito.mock(Socket.class);
        Mockito.doThrow(new IOException("simulated")).when(throwingSocket).close();

        // No exception should propagate.
        CloseUtil.closeQuietly(throwingSocket);
        // Verify that close() was indeed invoked.
        Mockito.verify(throwingSocket, Mockito.times(1)).close();

        // 3. Normal socket – close() should be called without issues.
        Socket normalSocket = Mockito.mock(Socket.class);
        // No special behaviour; close() does nothing.

        CloseUtil.closeQuietly(normalSocket);
        Mockito.verify(normalSocket, Mockito.times(1)).close();

        // If we reach this point, all expectations are satisfied.
        assertThat("closeQuietly executed without throwing", true, is(true));
    }
}
