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
     *   <li>does nothing when the argument is {@code null},</li>
     *   <li>closes a normal {@link ServerSocket} without throwing,</li>
     *   <li>suppresses an {@link IOException} thrown by {@link ServerSocket#close()}.</li>
     * </ul>
     */
    @Test
    public void testCloseQuietly() throws Exception {
        // 1. Null argument – should simply return without exception.
        CloseUtil.closeQuietly((ServerSocket) null);

        // 2. Normal ServerSocket – should be closed after the call.
        ServerSocket normalSocket = new ServerSocket(0); // bind to any free port
        assertFalse("Socket should be open before closeQuietly", normalSocket.isClosed());
        CloseUtil.closeQuietly(normalSocket);
        assertTrue("Socket should be closed after closeQuietly", normalSocket.isClosed());

        // 3. ServerSocket that throws IOException on close – the exception must be suppressed.
        ThrowingServerSocket throwingSocket = new ThrowingServerSocket();
        assertFalse("Throwing socket should be open before closeQuietly", throwingSocket.isClosed());
        try {
            CloseUtil.closeQuietly(throwingSocket);
            // No exception should propagate; reaching this line means the method behaved correctly.
        } catch (Exception e) {
            fail("closeQuietly should suppress IOException, but propagated: " + e);
        }
        // The socket remains open because close() threw; we just verify that no exception escaped.
        assertFalse("Throwing socket should still be open because close() threw", throwingSocket.isClosed());
        // Clean up the socket manually to avoid resource leak.
        throwingSocket.forceClose();
    }

    /**
     * A {@link ServerSocket} that deliberately throws an {@link IOException}
     * when {@link #close()} is invoked.
     */
    private static class ThrowingServerSocket extends ServerSocket {
        private boolean closed = false;

        ThrowingServerSocket() throws IOException {
            super(0); // bind to any free port
        }

        @Override
        public void close() throws IOException {
            // Simulate a failure during close.
            throw new IOException("forced exception for testing");
        }

        /**
         * Helper to really close the underlying socket after the test,
         * bypassing the overridden {@code close()}.
         */
        void forceClose() throws IOException {
            super.close();
            closed = true;
        }

        @Override
        public boolean isClosed() {
            return closed || super.isClosed();
        }
    }
}
