package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayInputStream;
import java.io.Closeable;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Comprehensive JUnit‑4 test suite for {@link CloseUtil}.
 *
 * <p>The suite covers:
 * <ul>
 *   <li>Normal closing of {@link Closeable}, {@link Socket} and {@link ServerSocket}.</li>
 *   <li>Null arguments – the utility must simply return.</li>
 *   <li>Objects whose {@code close()} throws {@link IOException};
 *       the exception must be suppressed.</li>
 *   <li>Idempotent closing (already closed sockets).</li>
 * </ul>
 *
 * <p>No mocking frameworks are used; real JDK objects are created.
 * Helper classes that deliberately throw {@code IOException} are defined
 * as static inner classes of the test.
 */
public class CloseUtilTest {

    /* --------------------------------------------------------------------- *
     * Helper types that deliberately fail on close().
     * --------------------------------------------------------------------- */

    /** A {@link Closeable} whose {@code close()} always throws {@link IOException}. */
    private static class BadCloseable implements Closeable {
        @Override
        public void close() throws IOException {
            throw new IOException("forced Closeable failure");
        }
    }

    /** A {@link Socket} whose {@code close()} always throws {@link IOException}. */
    private static class BadSocket extends Socket {
        @Override
        public void close() throws IOException {
            throw new IOException("forced Socket failure");
        }
    }

    /** A {@link ServerSocket} whose {@code close()} always throws {@link IOException}. */
    private static class BadServerSocket extends ServerSocket {
        BadServerSocket() throws IOException {
            super(); // bind to an anonymous free port
        }

        @Override
        public void close() throws IOException {
            throw new IOException("forced ServerSocket failure");
        }
    }

    /* --------------------------------------------------------------------- *
     * Tests for closeQuietly(Closeable)
     * --------------------------------------------------------------------- */

    @Test
    public void closeQuietly_Closeable_NullArgument() {
        // Should simply return without throwing.
        CloseUtil.closeQuietly((Closeable) null);
    }

    @Test
    public void closeQuietly_Closeable_NormalClose() throws IOException {
        // ByteArrayInputStream implements Closeable and its close() never throws.
        ByteArrayInputStream bais = new ByteArrayInputStream(new byte[0]);
        CloseUtil.closeQuietly(bais);
        // No exception means success – there is nothing else to assert.
    }

    @Test
    public void closeQuietly_Closeable_ExceptionSuppressed() {
        // BadCloseable throws IOException on close(); the utility must swallow it.
        BadCloseable bad = new BadCloseable();
        CloseUtil.closeQuietly(bad);
        // If an exception propagates the test would fail.
    }

    /* --------------------------------------------------------------------- *
     * Tests for closeQuietly(Socket)
     * --------------------------------------------------------------------- */

    @Test
    public void closeQuietly_Socket_NullArgument() {
        CloseUtil.closeQuietly((Socket) null);
    }

    @Test
    public void closeQuietly_Socket_NormalClose() throws IOException {
        // Create a real server socket and a client socket that connects to it.
        ServerSocket server = new ServerSocket(0); // bind to any free port
        Socket client = new Socket("localhost", server.getLocalPort());

        assertFalse("Socket should be open before closeQuietly", client.isClosed());

        CloseUtil.closeQuietly(client);
        assertTrue("Socket must be closed after closeQuietly", client.isClosed());

        server.close(); // clean up
    }

    @Test
    public void closeQuietly_Socket_AlreadyClosed() throws IOException {
        ServerSocket server = new ServerSocket(0);
        Socket client = new Socket("localhost", server.getLocalPort());

        client.close(); // explicitly close first
        assertTrue("Socket must be closed before invoking closeQuietly", client.isClosed());

        // Calling closeQuietly on an already‑closed socket must not throw.
        CloseUtil.closeQuietly(client);

        server.close();
    }

    @Test
    public void closeQuietly_Socket_ExceptionSuppressed() {
        // BadSocket throws IOException on close().
        BadSocket bad = new BadSocket();
        CloseUtil.closeQuietly(bad);
        // No exception should escape the utility method.
    }

    /* --------------------------------------------------------------------- *
     * Tests for closeQuietly(ServerSocket)
     * --------------------------------------------------------------------- */

    @Test
    public void closeQuietly_ServerSocket_NullArgument() {
        CloseUtil.closeQuietly((ServerSocket) null);
    }

    @Test
    public void closeQuietly_ServerSocket_NormalClose() throws IOException {
        ServerSocket server = new ServerSocket(0);
        assertFalse("ServerSocket should be open before closeQuietly", server.isClosed());

        CloseUtil.closeQuietly(server);
        assertTrue("ServerSocket must be closed after closeQuietly", server.isClosed());
    }

    @Test
    public void closeQuietly_ServerSocket_ExceptionSuppressed() throws IOException {
        // BadServerSocket throws IOException on close().
        BadServerSocket bad = new BadServerSocket();
        CloseUtil.closeQuietly(bad);
        // The exception is suppressed – test passes if no exception propagates.
    }
}
