package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.Closeable;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Comprehensive JUnit‑4 test suite for {@link CloseUtil}.
 *
 * The tests verify:
 * <ul>
 *   <li>Correct handling of {@code null} arguments.</li>
 *   <li>That the underlying {@code close()} method is invoked for normal objects.</li>
 *   <li>That {@code IOException}s thrown by {@code close()} are suppressed
 *       and do not propagate to the caller.</li>
 * </ul>
 *
 * Only real objects (or simple concrete subclasses) are used – no mocking
 * frameworks are required, satisfying the constraint to avoid mocking or
 * subclass‑ing abstract library types.
 */
public class CloseUtilTest {

    /* --------------------------------------------------------------------- */
    /* Helper concrete implementations that let us observe close behaviour. */
    /* --------------------------------------------------------------------- */

    /** A {@link Closeable} that records that {@code close()} was called
     *  and then throws an {@link IOException}. */
    private static class ThrowingCloseable implements Closeable {
        boolean closed = false;

        @Override
        public void close() throws IOException {
            closed = true;
            throw new IOException("forced Closeable exception");
        }
    }

    /** A {@link Closeable} that records successful close without throwing. */
    private static class FlagCloseable implements Closeable {
        boolean closed = false;

        @Override
        public void close() throws IOException {
            closed = true;
        }
    }

    /** A {@link Socket} subclass that records close and throws an {@link IOException}. */
    private static class ThrowingSocket extends Socket {
        boolean closed = false;

        @Override
        public void close() throws IOException {
            closed = true;
            throw new IOException("forced Socket exception");
        }
    }

    /** A {@link Socket} subclass that records successful close. */
    private static class FlagSocket extends Socket {
        boolean closed = false;

        @Override
        public void close() throws IOException {
            closed = true;
        }
    }

    /** A {@link ServerSocket} subclass that records close and throws an {@link IOException}. */
    private static class ThrowingServerSocket extends ServerSocket {
        boolean closed = false;

        ThrowingServerSocket() throws IOException {
            super(); // bind to any free port
        }

        @Override
        public void close() throws IOException {
            closed = true;
            throw new IOException("forced ServerSocket exception");
        }
    }

    /** A {@link ServerSocket} subclass that records successful close. */
    private static class FlagServerSocket extends ServerSocket {
        boolean closed = false;

        FlagServerSocket() throws IOException {
            super(); // bind to any free port
        }

        @Override
        public void close() throws IOException {
            closed = true;
        }
    }

    /* --------------------------------------------------------------------- */
    /* Tests for the CloseUtil.closeQuietly(Closeable) overload               */
    /* --------------------------------------------------------------------- */

    @Test
    public void closeQuietly_Closeable_NullArgumentDoesNothing() {
        // Should simply return without throwing any exception.
        CloseUtil.closeQuietly((Closeable) null);
    }

    @Test
    public void closeQuietly_Closeable_NormalCloseIsInvoked() {
        FlagCloseable closeable = new FlagCloseable();
        CloseUtil.closeQuietly(closeable);
        assertTrue("close() should have been called on the Closeable", closeable.closed);
    }

    @Test
    public void closeQuietly_Closeable_IOExceptionIsSuppressed() {
        ThrowingCloseable closeable = new ThrowingCloseable();
        // The method must not propagate the IOException.
        CloseUtil.closeQuietly(closeable);
        assertTrue("close() should have been attempted even though it threw", closeable.closed);
        // No exception means the test passes.
    }

    /* --------------------------------------------------------------------- */
    /* Tests for the CloseUtil.closeQuietly(Socket) overload                  */
    /* --------------------------------------------------------------------- */

    @Test
    public void closeQuietly_Socket_NullArgumentDoesNothing() {
        CloseUtil.closeQuietly((Socket) null);
    }

    @Test
    public void closeQuietly_Socket_NormalCloseIsInvoked() {
        FlagSocket socket = new FlagSocket();
        CloseUtil.closeQuietly(socket);
        assertTrue("close() should have been called on the Socket", socket.closed);
    }

    @Test
    public void closeQuietly_Socket_IOExceptionIsSuppressed() {
        ThrowingSocket socket = new ThrowingSocket();
        CloseUtil.closeQuietly(socket);
        assertTrue("close() should have been attempted on the Socket", socket.closed);
    }

    /* --------------------------------------------------------------------- */
    /* Tests for the CloseUtil.closeQuietly(ServerSocket) overload            */
    /* --------------------------------------------------------------------- */

    @Test
    public void closeQuietly_ServerSocket_NullArgumentDoesNothing() {
        CloseUtil.closeQuietly((ServerSocket) null);
    }

    @Test
    public void closeQuietly_ServerSocket_NormalCloseIsInvoked() throws IOException {
        FlagServerSocket serverSocket = new FlagServerSocket();
        CloseUtil.closeQuietly(serverSocket);
        assertTrue("close() should have been called on the ServerSocket", serverSocket.closed);
    }

    @Test
    public void closeQuietly_ServerSocket_IOExceptionIsSuppressed() throws IOException {
        ThrowingServerSocket serverSocket = new ThrowingServerSocket();
        CloseUtil.closeQuietly(serverSocket);
        assertTrue("close() should have been attempted on the ServerSocket", serverSocket.closed);
    }
}
