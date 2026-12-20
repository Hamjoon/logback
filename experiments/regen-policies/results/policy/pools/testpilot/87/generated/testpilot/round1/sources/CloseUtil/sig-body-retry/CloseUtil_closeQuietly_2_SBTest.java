package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.IOException;
import java.net.Socket;

/**
 * Tests for {@link CloseUtil#closeQuietly(Socket)}.
 * The single test method verifies three behaviours:
 * <ul>
 *   <li>Calling with {@code null} does not throw.</li>
 *   <li>If {@code Socket#close()} throws an {@link IOException},
 *       the exception is swallowed.</li>
 *   <li>If {@code Socket#close()} succeeds, the method simply returns.</li>
 * </ul>
 */
public class CloseUtil_closeQuietly_2_SBTest {

    @Test
    public void testCloseQuietly() throws Exception {
        // 1. Null socket – should be a no‑op and not throw.
        // Cast null to Socket to disambiguate the overloaded methods.
        CloseUtil.closeQuietly((Socket) null);

        // 2. Socket whose close() throws IOException – the exception must be swallowed.
        Socket throwingSocket = Mockito.mock(Socket.class);
        Mockito.doThrow(new IOException("simulated failure")).when(throwingSocket).close();

        // The method must not propagate the exception.
        CloseUtil.closeQuietly(throwingSocket);
        // Verify that close() was indeed invoked.
        Mockito.verify(throwingSocket).close();

        // 3. Socket whose close() succeeds – just ensure close() is called.
        Socket normalSocket = Mockito.mock(Socket.class);
        // No special behaviour; close() will do nothing.
        CloseUtil.closeQuietly(normalSocket);
        Mockito.verify(normalSocket).close();
    }
}
