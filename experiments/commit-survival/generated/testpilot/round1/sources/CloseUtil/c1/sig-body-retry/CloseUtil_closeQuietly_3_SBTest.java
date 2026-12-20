package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.IOException;
import java.net.ServerSocket;

/**
 * Tests for {@link CloseUtil#closeQuietly(ServerSocket)}.
 */
public class CloseUtil_closeQuietly_3_SBTest {

    /**
     * Verifies that {@code closeQuietly}:
     * <ul>
     *   <li>does nothing when the argument is {@code null}</li>
     *   <li>closes a normally functioning {@link ServerSocket}</li>
     *   <li>swallows an {@link IOException} thrown by {@link ServerSocket#close()}</li>
     * </ul>
     */
    @Test
    public void testCloseQuietly() throws Exception {
        // 1. Null argument – should simply return without throwing.
        // Cast null to ServerSocket to avoid ambiguity with the overload that accepts Socket.
        CloseUtil.closeQuietly((ServerSocket) null);

        // 2. Normal close – the socket should be closed after the call.
        ServerSocket normalSocket = new ServerSocket(0); // bind to an ephemeral port
        assertFalse("Socket should not be closed initially", normalSocket.isClosed());
        CloseUtil.closeQuietly(normalSocket);
        assertTrue("Socket should be closed after closeQuietly", normalSocket.isClosed());

        // 3. Exception swallowing – a ServerSocket whose close() throws IOException.
        class ThrowingServerSocket extends ServerSocket {
            ThrowingServerSocket() throws IOException {
                super(); // creates an unbound socket; that's fine for this test
            }

            @Override
            public void close() throws IOException {
                throw new IOException("forced for test");
            }
        }

        ServerSocket throwingSocket = new ThrowingServerSocket();
        // Ensure the method does not propagate the exception.
        try {
            CloseUtil.closeQuietly(throwingSocket);
        } catch (Exception e) {
            fail("closeQuietly should swallow IOException, but propagated: " + e);
        }
        // No further state can be asserted because the socket remains unclosed,
        // but the absence of an exception proves the desired behaviour.
    }
}
