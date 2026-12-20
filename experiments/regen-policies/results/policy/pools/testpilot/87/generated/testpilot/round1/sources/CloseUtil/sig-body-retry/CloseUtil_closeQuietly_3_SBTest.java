package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.IOException;
import java.net.ServerSocket;

/**
 * Tests for {@link CloseUtil#closeQuietly(ServerSocket)}.
 * The single test method covers:
 * <ul>
 *   <li>null argument – should be a no‑op.</li>
 *   <li>normal close – the socket becomes closed.</li>
 *   <li>exception during close – the IOException is swallowed.</li>
 * </ul>
 */
public class CloseUtil_closeQuietly_3_SBTest {

    /**
     * Verifies that {@code closeQuietly} behaves correctly for the three
     * relevant scenarios described above.
     */
    @Test
    public void testCloseQuietly() throws Exception {
        // 1. Null argument – must not throw.
        // Cast null to ServerSocket to avoid ambiguity with the overload that takes a Socket.
        CloseUtil.closeQuietly((ServerSocket) null);

        // 2. Normal close – socket should be closed after the call.
        ServerSocket normalSocket = new ServerSocket(0); // bind to an ephemeral port
        assertFalse("Socket should be open before closeQuietly", normalSocket.isClosed());
        CloseUtil.closeQuietly(normalSocket);
        assertTrue("Socket should be closed after closeQuietly", normalSocket.isClosed());

        // 3. IOException during close – the exception must be swallowed.
        class ThrowingServerSocket extends ServerSocket {
            ThrowingServerSocket() throws IOException {
                super(0);
            }
            @Override
            public void close() throws IOException {
                throw new IOException("forced for test");
            }
        }
        ServerSocket throwingSocket = new ThrowingServerSocket();
        // The call must not propagate the IOException.
        try {
            CloseUtil.closeQuietly(throwingSocket);
        } catch (Exception e) {
            fail("closeQuietly should swallow IOException, but threw: " + e);
        }
        // No further state can be asserted because the socket never actually closed,
        // but reaching this point confirms the exception was ignored.
    }
}
