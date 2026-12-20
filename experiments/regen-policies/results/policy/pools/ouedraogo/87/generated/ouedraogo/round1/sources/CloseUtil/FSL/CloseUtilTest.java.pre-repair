package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.Closeable;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Comprehensive tests for {@link CloseUtil}.
 */
public class CloseUtilTest {

    /* -------------------------------------------------
     *  Tests for closeQuietly(Closeable)
     * ------------------------------------------------- */

    @Test
    public void closeQuietlyCloseable_NullDoesNothing() {
        // should not throw any exception
        CloseUtil.closeQuietly((Closeable) null);
    }

    @Test
    public void closeQuietlyCloseable_NormalCloseIsInvoked() {
        final FlagCloseable closeable = new FlagCloseable();
        assertFalse("close() should not have been called yet", closeable.isClosed());
        CloseUtil.closeQuietly(closeable);
        assertTrue("close() should have been called", closeable.isClosed());
    }

    @Test
    public void closeQuietlyCloseable_IOExceptionIsSuppressed() {
        final IOExceptionCloseable closeable = new IOExceptionCloseable();
        // The method must swallow the exception – no exception should escape.
        CloseUtil.closeQuietly(closeable);
        // No further state to verify; the test passes if no exception is thrown.
    }

    /* -------------------------------------------------
     *  Tests for closeQuietly(Socket)
     * ------------------------------------------------- */

    @Test
    public void closeQuietlySocket_NullDoesNothing() {
        CloseUtil.closeQuietly((Socket) null);
    }

    @Test
    public void closeQuietlySocket_NormalClose() throws IOException {
        // Create an unconnected socket; closing it is safe and does not require a server.
        Socket socket = new Socket();
        assertFalse("Socket should initially be open", socket.isClosed());
        CloseUtil.closeQuietly(socket);
        assertTrue("Socket should be closed after closeQuietly", socket.isClosed());
    }

    @Test
    public void closeQuietlySocket_IOExceptionIsSuppressed() {
        Socket socket = new ThrowingSocket();
        // The overridden close() throws IOException; closeQuietly must swallow it.
        CloseUtil.closeQuietly(socket);
        // No exception means success.
    }

    /* -------------------------------------------------
     *  Tests for closeQuietly(ServerSocket)
     * ------------------------------------------------- */

    @Test
    public void closeQuietlyServerSocket_NullDoesNothing() {
        CloseUtil.closeQuietly((ServerSocket) null);
    }

    @Test
    public void closeQuietlyServerSocket_NormalClose() throws IOException {
        // Bind to an ephemeral port.
        ServerSocket serverSocket = new ServerSocket(0);
        assertFalse("ServerSocket should initially be open", serverSocket.isClosed());
        CloseUtil.closeQuietly(serverSocket);
        assertTrue("ServerSocket should be closed after closeQuietly", serverSocket.isClosed());
    }

    @Test
    public void closeQuietlyServerSocket_IOExceptionIsSuppressed() {
        ServerSocket serverSocket = new ThrowingServerSocket();
        CloseUtil.closeQuietly(serverSocket);
        // If no exception propagates, the test passes.
    }

    /* -------------------------------------------------
     *  Helper classes
     * ------------------------------------------------- */

    /** Simple Closeable that records whether close() was called. */
    private static class FlagCloseable implements Closeable {
        private boolean closed = false;

        @Override
        public void close() throws IOException {
            closed = true;
        }

        public boolean isClosed() {
            return closed;
        }
    }

    /** Closeable that always throws IOException on close(). */
    private static class IOExceptionCloseable implements Closeable {
        @Override
        public void close() throws IOException {
            throw new IOException("forced exception");
        }
    }

    /** Socket subclass that throws IOException when close() is invoked. */
    private static class ThrowingSocket extends Socket {
        @Override
        public void close() throws IOException {
            throw new IOException("forced socket exception");
        }
    }

    /** ServerSocket subclass that throws IOException when close() is invoked. */
    private static class ThrowingServerSocket extends ServerSocket {
        public ThrowingServerSocket() throws IOException {
            super(0); // bind to an ephemeral port; we will never use it.
        }

        @Override
        public void close() throws IOException {
            throw new IOException("forced server socket exception");
        }
    }
}
