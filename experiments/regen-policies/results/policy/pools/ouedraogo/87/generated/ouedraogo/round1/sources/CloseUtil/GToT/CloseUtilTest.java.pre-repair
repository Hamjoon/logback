package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.Closeable;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Comprehensive JUnit‑4 test suite for {@link CloseUtil}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Normal operation for {@code Closeable}, {@code Socket} and {@code ServerSocket}</li>
 *   <li>Null arguments (no exception should be thrown)</li>
 *   <li>Objects whose {@code close()} method throws {@link IOException}
 *       – the utility must suppress the exception.</li>
 * </ul>
 */
public class CloseUtilTest {

    /* --------------------------------------------------------------------- */
    /*  Helper implementations that deliberately throw IOException on close */
    /* --------------------------------------------------------------------- */

    /** A {@link Closeable} that records whether {@code close()} was called
     *  and optionally throws an {@link IOException}. */
    private static class TestCloseable implements Closeable {
        private final boolean throwOnClose;
        private boolean closed = false;

        TestCloseable(boolean throwOnClose) {
            this.throwOnClose = throwOnClose;
        }

        @Override
        public void close() throws IOException {
            closed = true;
            if (throwOnClose) {
                throw new IOException("forced");
            }
        }

        boolean isClosed() {
            return closed;
        }
    }

    /** A {@link Socket} subclass that throws an {@link IOException} when closed. */
    private static class ThrowingSocket extends Socket {
        @Override
        public void close() throws IOException {
            throw new IOException("forced");
        }
    }

    /** A {@link ServerSocket} subclass that throws an {@link IOException} when closed. */
    private static class ThrowingServerSocket extends ServerSocket {
        ThrowingServerSocket() throws IOException {
            // bind to an ephemeral port – the actual port is irrelevant
            super(0);
        }

        @Override
        public void close() throws IOException {
            throw new IOException("forced");
        }
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for CloseUtil.closeQuietly(Closeable)                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void closeQuietly_Closeable_Normal() {
        TestCloseable closeable = new TestCloseable(false);
        CloseUtil.closeQuietly(closeable);
        assertTrue("Closeable should have been closed", closeable.isClosed());
    }

    @Test
    public void closeQuietly_Closeable_ThrowsIOException() {
        TestCloseable closeable = new TestCloseable(true);
        // The method must suppress the IOException – no exception should escape.
        CloseUtil.closeQuietly(closeable);
        assertTrue("Closeable should have been closed even if it threw", closeable.isClosed());
    }

    @Test
    public void closeQuietly_Closeable_Null() {
        // Passing null must be a no‑op and must not throw.
        CloseUtil.closeQuietly((Closeable) null);
        // nothing to assert – test passes if no exception is thrown.
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for CloseUtil.closeQuietly(Socket)                              */
    /* --------------------------------------------------------------------- */

    @Test
    public void closeQuietly_Socket_Normal() throws IOException {
        // Create an unconnected socket; it can be safely closed.
        Socket socket = new Socket();
        assertFalse("Socket should be open before closing", socket.isClosed());

        CloseUtil.closeQuietly(socket);
        assertTrue("Socket should be closed after closeQuietly", socket.isClosed());
    }

    @Test
    public void closeQuietly_Socket_ThrowsIOException() {
        Socket socket = new ThrowingSocket();
        // The utility must swallow the IOException.
        CloseUtil.closeQuietly(socket);
        // The socket is still considered open because close() threw before state change.
        // No assertion on state – only that no exception propagates.
    }

    @Test
    public void closeQuietly_Socket_Null() {
        CloseUtil.closeQuietly((Socket) null);
        // No exception expected.
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for CloseUtil.closeQuietly(ServerSocket)                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void closeQuietly_ServerSocket_Normal() throws IOException {
        ServerSocket serverSocket = new ServerSocket(0); // bind to any free port
        assertFalse("ServerSocket should be open before closing", serverSocket.isClosed());

        CloseUtil.closeQuietly(serverSocket);
        assertTrue("ServerSocket should be closed after closeQuietly", serverSocket.isClosed());
    }

    @Test
    public void closeQuietly_ServerSocket_ThrowsIOException() throws IOException {
        ServerSocket serverSocket = new ThrowingServerSocket();
        // The utility must swallow the forced IOException.
        CloseUtil.closeQuietly(serverSocket);
        // No exception should be thrown; we do not check isClosed because the overridden
        // close never actually closed the underlying socket.
    }

    @Test
    public void closeQuietly_ServerSocket_Null() {
        CloseUtil.closeQuietly((ServerSocket) null);
        // No exception expected.
    }

    /* --------------------------------------------------------------------- */
    /*  Reflection of public method signatures (for documentation)          */
    /* --------------------------------------------------------------------- */

    /**
     * Utility method to list the public signatures of {@link CloseUtil}.
     * Not part of the test execution – kept for completeness.
     */
    @SuppressWarnings("unused")
    private void listPublicSignatures() {
        // Expected signatures (used by the first step of the described process):
        // public static void closeQuietly(Closeable closeable)
        // public static void closeQuietly(Socket socket)
        // public static void closeQuietly(ServerSocket serverSocket)
    }
}
