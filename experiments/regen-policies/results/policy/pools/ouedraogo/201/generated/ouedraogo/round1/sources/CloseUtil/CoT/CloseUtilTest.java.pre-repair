package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.Closeable;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Test suite for {@link CloseUtil}.
 *
 * The tests cover:
 * 1. Normal operation for each overload.
 * 2. Null arguments (should be ignored without exception).
 * 3. Already‑closed resources.
 * 4. Scenarios where {@code close()} throws {@link IOException}
 *    – the exception must be suppressed.
 *
 * No external mocking frameworks are used; real objects or tiny
 * concrete helper classes are created instead.
 */
public class CloseUtilTest {

    /* -----------------------------------------------------------
     *  Helper implementations
     * ----------------------------------------------------------- */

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

    /** A {@link Socket} subclass that can be instructed to throw an {@link IOException}
     *  when {@code close()} is invoked. */
    private static class IOExceptionSocket extends Socket {
        private final boolean throwOnClose;
        private boolean closeInvoked = false;

        IOExceptionSocket(boolean throwOnClose) {
            this.throwOnClose = throwOnClose;
        }

        @Override
        public void close() throws IOException {
            closeInvoked = true;
            if (throwOnClose) {
                throw new IOException("forced socket close failure");
            }
            super.close();
        }

        boolean isCloseInvoked() {
            return closeInvoked;
        }
    }

    /** A {@link ServerSocket} subclass that can be instructed to throw an {@link IOException}
     *  when {@code close()} is invoked. */
    private static class IOExceptionServerSocket extends ServerSocket {
        private final boolean throwOnClose;
        private boolean closeInvoked = false;

        IOExceptionServerSocket(int port, boolean throwOnClose) throws IOException {
            super(port);
            this.throwOnClose = throwOnClose;
        }

        @Override
        public void close() throws IOException {
            closeInvoked = true;
            if (throwOnClose) {
                throw new IOException("forced server socket close failure");
            }
            super.close();
        }

        boolean isCloseInvoked() {
            return closeInvoked;
        }
    }

    /* -----------------------------------------------------------
     *  Public method signatures (extracted)
     * -----------------------------------------------------------
     *
     * public static void closeQuietly(Closeable closeable)
     * public static void closeQuietly(Socket socket)
     * public static void closeQuietly(ServerSocket serverSocket)
     *
     */

    /* -----------------------------------------------------------
     *  Basic functional tests
     * ----------------------------------------------------------- */

    @Test
    public void testCloseQuietly_Closeable_Success() {
        TestCloseable closeable = new TestCloseable(false);
        CloseUtil.closeQuietly(closeable);
        assertTrue("Closeable should have been closed", closeable.isClosed());
    }

    @Test
    public void testCloseQuietly_Socket_Success() throws IOException {
        Socket socket = new Socket(); // unconnected socket – safe to close
        CloseUtil.closeQuietly(socket);
        assertTrue("Socket should be closed", socket.isClosed());
    }

    @Test
    public void testCloseQuietly_ServerSocket_Success() throws IOException {
        ServerSocket serverSocket = new ServerSocket(0); // bind to any free port
        CloseUtil.closeQuietly(serverSocket);
        assertTrue("ServerSocket should be closed", serverSocket.isClosed());
    }

    /* -----------------------------------------------------------
     *  Null argument tests (edge case)
     * ----------------------------------------------------------- */

    @Test
    public void testCloseQuietly_Closeable_Null() {
        // Should simply return without throwing
        CloseUtil.closeQuietly((Closeable) null);
    }

    @Test
    public void testCloseQuietly_Socket_Null() {
        CloseUtil.closeQuietly((Socket) null);
    }

    @Test
    public void testCloseQuietly_ServerSocket_Null() {
        CloseUtil.closeQuietly((ServerSocket) null);
    }

    /* -----------------------------------------------------------
     *  Already‑closed resources (edge case)
     * ----------------------------------------------------------- */

    @Test
    public void testCloseQuietly_Socket_AlreadyClosed() throws IOException {
        Socket socket = new Socket();
        socket.close(); // close it first
        assertTrue(socket.isClosed());
        // second call must not throw
        CloseUtil.closeQuietly(socket);
        assertTrue("Socket should remain closed", socket.isClosed());
    }

    @Test
    public void testCloseQuietly_ServerSocket_AlreadyClosed() throws IOException {
        ServerSocket serverSocket = new ServerSocket(0);
        serverSocket.close();
        assertTrue(serverSocket.isClosed());
        CloseUtil.closeQuietly(serverSocket);
        assertTrue("ServerSocket should remain closed", serverSocket.isClosed());
    }

    /* -----------------------------------------------------------
     *  IOException suppression tests
     * ----------------------------------------------------------- */

    @Test
    public void testCloseQuietly_Closeable_IOExceptionSuppressed() {
        TestCloseable closeable = new TestCloseable(true);
        // The method must swallow the IOException – test by ensuring no exception propagates
        CloseUtil.closeQuietly(closeable);
        assertTrue("Closeable's close() should have been invoked even if it threw", closeable.isClosed());
    }

    @Test
    public void testCloseQuietly_Socket_IOExceptionSuppressed() {
        IOExceptionSocket socket = new IOExceptionSocket(true);
        // No exception should escape
        CloseUtil.closeQuietly(socket);
        assertTrue("Socket close() should have been invoked", socket.isCloseInvoked());
        // The socket may still be considered not closed because super.close() was not called,
        // but the contract of CloseUtil is only to suppress the exception.
    }

    @Test
    public void testCloseQuietly_ServerSocket_IOExceptionSuppressed() throws IOException {
        IOExceptionServerSocket serverSocket = new IOExceptionServerSocket(0, true);
        CloseUtil.closeQuietly(serverSocket);
        assertTrue("ServerSocket close() should have been invoked", serverSocket.isCloseInvoked());
        // As with the socket case, we only verify suppression of the exception.
    }
}
