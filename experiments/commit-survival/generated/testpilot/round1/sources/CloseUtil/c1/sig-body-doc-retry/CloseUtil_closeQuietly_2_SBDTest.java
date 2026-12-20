package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import java.io.IOException;
import java.net.Socket;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CloseUtil#closeQuietly(Socket)}.
 */
public class CloseUtil_closeQuietly_2_SBDTest {

    @Test
    public void testCloseQuietly() throws Exception {
        // 1. Null socket – should be a no‑op and not throw.
        // Cast null to Socket to avoid ambiguity with the ServerSocket overload.
        CloseUtil.closeQuietly((Socket) null);

        // 2. Socket that closes without exception – verify close() is invoked.
        Socket normalSocket = Mockito.mock(Socket.class);
        CloseUtil.closeQuietly(normalSocket);
        Mockito.verify(normalSocket, Mockito.times(1)).close();

        // 3. Socket whose close() throws IOException – the exception must be suppressed.
        Socket throwingSocket = Mockito.mock(Socket.class);
        Mockito.doThrow(new IOException("simulated failure")).when(throwingSocket).close();

        // The call must not propagate the IOException.
        CloseUtil.closeQuietly(throwingSocket);
        Mockito.verify(throwingSocket, Mockito.times(1)).close();
    }
}
