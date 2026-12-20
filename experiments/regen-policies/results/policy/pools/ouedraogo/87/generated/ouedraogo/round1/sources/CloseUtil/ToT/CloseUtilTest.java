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
 * <p>Each public {@code closeQuietly(...)} overload is exercised with:
 *
 * <ul>
 *   <li>Normal usage – the resource closes without throwing.</li>
 *   <li>Null argument – method should return silently.</li>
 *   <li>Error scenario – the {@code close()} call throws {@link IOException};
 *       the exception must be suppressed and not propagated.</li>
 * </ul>
 *
 * <p>The tests use real JDK objects (or tiny concrete subclasses) – no mocking
 * frameworks are employed, respecting the constraint to avoid mocking or
 * subclassing abstract classes/interfaces from the Logback library.</p>
 */
public class CloseUtilTest {

    /* -----------------------------------------------------------
     *  Helper types used to provoke an IOException on close()
     * ----------------------------------------------------------- */

    /** A {@link Closeable} whose {@code close()} always throws {@link IOException}. */
    private static class ThrowingCloseable implements Closeable {
        private boolean closed = false;

        @Override
        public void close() throws IOException {
            closed = true;
            throw new IOException("forced exception");
        }

        public boolean isClosed() {
            return closed;
        }
    }

    /** A {@link Socket} subclass that throws {@link IOException} when {@code close()} is invoked. */
    private static class ThrowingSocket extends Socket {
        private boolean closed = false;

        @Override
        public synchronized void close() throws IOException {
            closed = true;
            throw new IOException("forced socket exception");
        }

        public boolean isClosedExplicitly() {
            return closed;
        }
    }

    /** A {@link ServerSocket} subclass that throws {@link IOException} when {@code close()} is invoked. */
    private static class ThrowingServerSocket extends ServerSocket {
        private boolean closed = false;

        public ThrowingServerSocket() throws IOException {
            super(); // bind to an anonymous port
        }

        @Override
        public synchronized void close() throws IOException {
            closed = true;
            throw new IOException("forced server socket exception");
        }

        public boolean isClosedExplicitly() {
            return closed;
        }
    }

    /* -----------------------------------------------------------
     *  Tests for closeQuietly(Closeable)
     * ----------------------------------------------------------- */

    @Test
    public void closeQuietly_Closeable_NullArgument() {
        // Should simply return without throwing.
        CloseUtil.closeQuietly((Closeable) null);
    }

    @Test
    public void closeQuietly_Closeable_NormalClose() throws IOException {
        // Use a real Closeable – ByteArrayOutputStream is a simple concrete class.
        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        assertFalse("Stream should be open initially", baos.size() < 0); // trivial check

        // No exception must be thrown.
        CloseUtil.closeQuietly(baos);

        // After close, writing should throw an IOException.
        try {
            baos.write(1);
            fail("Expected IOException after stream is closed");
        } catch (IOException expected) {
            // expected path
        }
    }

    @Test
    public void closeQuietly_Closeable_CloseThrowsIOException() {
        ThrowingCloseable tc = new ThrowingCloseable();
        // The method must swallow the IOException.
        CloseUtil.closeQuietly(tc);
        // Verify that close() was indeed invoked.
        assertTrue("Closeable should have attempted to close", tc.isClosed());
        // No exception propagated – test passes if we reach here.
    }

    /* -----------------------------------------------------------
     *  Tests for closeQuietly(Socket)
     * ----------------------------------------------------------- */

    @Test
    public void closeQuietly_Socket_NullArgument() {
        CloseUtil.closeQuietly((Socket) null);
    }

    @Test
    public void closeQuietly_Socket_NormalClose() throws IOException {
        // Create a real socket bound to localhost (loopback) on an available port.
        ServerSocket server = new ServerSocket(0); // OS chooses free port
        Socket client = new Socket("127.0.0.1", server.getLocalPort());

        // Ensure socket is initially open.
        assertFalse("Socket should be open before close", client.isClosed());

        // Close quietly – no exception expected.
        CloseUtil.closeQuietly(client);

        // Verify the socket reports closed.
        assertTrue("Socket should be closed after closeQuietly", client.isClosed());

        // Clean up the server side.
        server.close();
    }

    @Test
    public void closeQuietly_Socket_CloseThrowsIOException() {
        ThrowingSocket ts = new ThrowingSocket();

        // The method must swallow the IOException.
        CloseUtil.closeQuietly(ts);

        // Verify that our overridden close() was called.
        assertTrue("ThrowingSocket should have attempted to close", ts.isClosedExplicitly());
    }

    /* -----------------------------------------------------------
     *  Tests for closeQuietly(ServerSocket)
     * ----------------------------------------------------------- */

    @Test
    public void closeQuietly_ServerSocket_NullArgument() {
        CloseUtil.closeQuietly((ServerSocket) null);
    }

    @Test
    public void closeQuietly_ServerSocket_NormalClose() throws IOException {
        ServerSocket server = new ServerSocket(0); // bind to an anonymous port
        assertFalse("ServerSocket should be open before close", server.isClosed());

        CloseUtil.closeQuietly(server);

        assertTrue("ServerSocket should be closed after closeQuietly", server.isClosed());
    }

    @Test
    public void closeQuietly_ServerSocket_CloseThrowsIOException() throws IOException {
        ThrowingServerSocket tss = new ThrowingServerSocket();

        // The method must swallow the IOException.
        CloseUtil.closeQuietly(tss);

        // Verify that our overridden close() was called.
        assertTrue("ThrowingServerSocket should have attempted to close", tss.isClosedExplicitly());
    }
}
