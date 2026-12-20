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
 * <p>The suite covers:
 * <ul>
 *   <li>Normal successful close for {@code Closeable}, {@code Socket} and {@code ServerSocket}.</li>
 *   <li>Null arguments – the method must simply return without throwing.</li>
 *   <li>Resources that throw {@link IOException} on {@code close()} – the exception must be
 *       suppressed and not propagated.</li>
 *   <li>Idempotent close – calling the utility on an already‑closed resource must not fail.</li>
 * </ul>
 *
 * <p>Only real objects (or small test‑only subclasses) are used; no mocking frameworks are employed,
 * respecting the constraint to avoid mocking or subclassing library abstract types.
 */
public class CloseUtilTest {

    /* -------------------------------------------------------------
     *  Helper classes that deliberately throw IOException on close()
     * ------------------------------------------------------------- */

    /** A {@link Closeable} that always throws {@link IOException} when closed. */
    private static class ThrowingCloseable implements Closeable {
        @Override
        public void close() throws IOException {
            throw new IOException("forced exception from ThrowingCloseable");
        }
    }

    /** A {@link Socket} subclass that always throws {@link IOException} on close(). */
    private static class ThrowingSocket extends Socket {
        @Override
        public void close() throws IOException {
            throw new IOException("forced exception from ThrowingSocket");
        }
    }

    /** A {@link ServerSocket} subclass that always throws {@link IOException} on close(). */
    private static class ThrowingServerSocket extends ServerSocket {
        public ThrowingServerSocket() throws IOException {
            super(); // bind to an arbitrary free port
        }

        @Override
        public void close() throws IOException {
            throw new IOException("forced exception from ThrowingServerSocket");
        }
    }

    /* -------------------------------------------------------------
     *  Tests for closeQuietly(Closeable)
     * ------------------------------------------------------------- */

    @Test
    public void closeQuietly_Closeable_normalClose() throws IOException {
        // Use a simple Closeable that records whether close() was invoked.
        class RecordingCloseable implements Closeable {
            boolean closed = false;
            @Override
            public void close() {
                closed = true;
            }
        }

        RecordingCloseable rc = new RecordingCloseable();
        assertFalse("pre‑condition: not closed yet", rc.closed);
        CloseUtil.closeQuietly(rc);
        assertTrue("closeQuietly should have closed the resource", rc.closed);
    }

    @Test
    public void closeQuietly_Closeable_nullArgument() {
        // Should simply return without throwing any exception.
        CloseUtil.closeQuietly((Closeable) null);
        // No assertion needed – the test passes if no exception is thrown.
    }

    @Test
    public void closeQuietly_Closeable_ioExceptionIsSuppressed() {
        Closeable throwing = new ThrowingCloseable();
        // The method must swallow the IOException; the test succeeds if no exception propagates.
        CloseUtil.closeQuietly(throwing);
    }

    /* -------------------------------------------------------------
     *  Tests for closeQuietly(Socket)
     * ------------------------------------------------------------- */

    @Test
    public void closeQuietly_Socket_normalClose() throws IOException {
        // Create a server socket to accept a connection; then create a client socket.
        try (ServerSocket server = new ServerSocket(0)) { // bind to any free port
            Socket client = new Socket("localhost", server.getLocalPort());
            assertFalse("socket should be open before closeQuietly", client.isClosed());

            CloseUtil.closeQuietly(client);
            assertTrue("socket must be closed after closeQuietly", client.isClosed());
        }
    }

    @Test
    public void closeQuietly_Socket_nullArgument() {
        CloseUtil.closeQuietly((Socket) null);
        // No exception → test passes.
    }

    @Test
    public void closeQuietly_Socket_ioExceptionIsSuppressed() {
        Socket throwingSocket = new ThrowingSocket();
        // Even though close() throws, closeQuietly must swallow it.
        CloseUtil.closeQuietly(throwingSocket);
    }

    @Test
    public void closeQuietly_Socket_alreadyClosed() throws IOException {
        // Create a socket, close it, then invoke closeQuietly again.
        try (ServerSocket server = new ServerSocket(0)) {
            Socket client = new Socket("localhost", server.getLocalPort());
            client.close(); // explicit close
            assertTrue("socket should be closed before second closeQuietly", client.isClosed());

            // Second invocation must not throw.
            CloseUtil.closeQuietly(client);
            assertTrue("socket must remain closed", client.isClosed());
        }
    }

    /* -------------------------------------------------------------
     *  Tests for closeQuietly(ServerSocket)
     * ------------------------------------------------------------- */

    @Test
    public void closeQuietly_ServerSocket_normalClose() throws IOException {
        ServerSocket server = new ServerSocket(0);
        assertFalse("server socket should be open before closeQuietly", server.isClosed());

        CloseUtil.closeQuietly(server);
        assertTrue("server socket must be closed after closeQuietly", server.isClosed());
    }

    @Test
    public void closeQuietly_ServerSocket_nullArgument() {
        CloseUtil.closeQuietly((ServerSocket) null);
        // No exception → test passes.
    }

    @Test
    public void closeQuietly_ServerSocket_ioExceptionIsSuppressed() throws IOException {
        ServerSocket throwingServer = new ThrowingServerSocket();
        // The IOException from close() must be suppressed.
        CloseUtil.closeQuietly(throwingServer);
    }

    @Test
    public void closeQuietly_ServerSocket_alreadyClosed() throws IOException {
        ServerSocket server = new ServerSocket(0);
        server.close(); // explicit close
        assertTrue("server socket should be closed before second closeQuietly", server.isClosed());

        // Second invocation must not throw.
        CloseUtil.closeQuietly(server);
        assertTrue("server socket must remain closed", server.isClosed());
    }
}
