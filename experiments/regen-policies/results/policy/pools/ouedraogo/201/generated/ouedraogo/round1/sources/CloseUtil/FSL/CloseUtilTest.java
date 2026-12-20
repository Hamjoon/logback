package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.Closeable;
import java.io.IOException;
import java.net.Socket;
import java.net.ServerSocket;

/**
 * Unit tests for {@link CloseUtil}.
 *
 * These tests cover:
 * <ul>
 *   <li>handling of {@code null} arguments</li>
 *   <li>normal successful close operations</li>
 *   <li>suppression of {@link IOException} thrown by the close operation</li>
 *   <li>state verification after closing (e.g., {@code isClosed()})</li>
 * </ul>
 */
public class CloseUtilTest {

    /** Simple {@link Closeable} implementation that can be instructed to throw an IOException. */
    private static class TestCloseable implements Closeable {
        private boolean closed = false;
        private final boolean throwOnClose;

        TestCloseable(boolean throwOnClose) {
            this.throwOnClose = throwOnClose;
        }

        @Override
        public void close() throws IOException {
            if (throwOnClose) {
                throw new IOException("forced exception");
            }
            closed = true;
        }

        boolean isClosed() {
            return closed;
        }
    }

    /** {@link Socket} subclass that always throws an {@link IOException} when closed. */
    private static class ThrowingSocket extends Socket {
        @Override
        public void close() throws IOException {
            throw new IOException("forced exception");
        }
    }

    /** {@link ServerSocket} subclass that always throws an {@link IOException} when closed. */
    private static class ThrowingServerSocket extends ServerSocket {
        ThrowingServerSocket() throws IOException {
            super(); // bind to an automatically allocated port
        }

        @Override
        public void close() throws IOException {
            throw new IOException("forced exception");
        }
    }

    /* --------------------------------------------------------------------- */
    /*                     Tests for closeQuietly(Closeable)                */
    /* --------------------------------------------------------------------- */

    @Test
    public void closeQuietlyCloseable_nullArgument() {
        // should simply return without throwing
        CloseUtil.closeQuietly((Closeable) null);
    }

    @Test
    public void closeQuietlyCloseable_normalClose() {
        TestCloseable closeable = new TestCloseable(false);
        CloseUtil.closeQuietly(closeable);
        assertTrue("Closeable should have been closed", closeable.isClosed());
    }

    @Test
    public void closeQuietlyCloseable_exceptionIsSuppressed() {
        TestCloseable closeable = new TestCloseable(true);
        // The method must not propagate the IOException
        CloseUtil.closeQuietly(closeable);
        // Since close threw, the internal flag remains false
        assertFalse("Closeable should not be marked closed when exception occurs", closeable.isClosed());
    }

    /* --------------------------------------------------------------------- */
    /*                     Tests for closeQuietly(Socket)                  */
    /* --------------------------------------------------------------------- */

    @Test
    public void closeQuietlySocket_nullArgument() {
        CloseUtil.closeQuietly((Socket) null);
    }

    @Test
    public void closeQuietlySocket_normalClose() throws IOException {
        Socket socket = new Socket(); // unconnected socket
        assertFalse("Socket should start open", socket.isClosed());
        CloseUtil.closeQuietly(socket);
        assertTrue("Socket should be closed after closeQuietly", socket.isClosed());
    }

    @Test
    public void closeQuietlySocket_exceptionIsSuppressed() {
        Socket socket = new ThrowingSocket();
        // No exception should escape the utility method
        CloseUtil.closeQuietly(socket);
        // The socket remains in its original state (still considered open)
        assertFalse("Socket should still report not closed after suppressed exception", socket.isClosed());
    }

    /* --------------------------------------------------------------------- */
    /*                     Tests for closeQuietly(ServerSocket)            */
    /* --------------------------------------------------------------------- */

    @Test
    public void closeQuietlyServerSocket_nullArgument() {
        CloseUtil.closeQuietly((ServerSocket) null);
    }

    @Test
    public void closeQuietlyServerSocket_normalClose() throws IOException {
        ServerSocket serverSocket = new ServerSocket(0); // bind to any free port
        assertFalse("ServerSocket should start open", serverSocket.isClosed());
        CloseUtil.closeQuietly(serverSocket);
        assertTrue("ServerSocket should be closed after closeQuietly", serverSocket.isClosed());
    }

    @Test
    public void closeQuietlyServerSocket_exceptionIsSuppressed() throws IOException {
        ServerSocket serverSocket = new ThrowingServerSocket();
        // The utility must swallow the IOException
        CloseUtil.closeQuietly(serverSocket);
        // The ServerSocket remains open because close threw
        assertFalse("ServerSocket should still be open after suppressed exception", serverSocket.isClosed());
        // Clean up the real socket to avoid resource leak in the test runner
        serverSocket.close();
    }
}
