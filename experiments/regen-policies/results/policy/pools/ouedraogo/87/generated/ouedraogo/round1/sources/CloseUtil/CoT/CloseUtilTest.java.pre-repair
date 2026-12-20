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
 * Public methods extracted from {@code CloseUtil}:
 * <ul>
 *   <li>public static void closeQuietly(Closeable closeable)</li>
 *   <li>public static void closeQuietly(Socket socket)</li>
 *   <li>public static void closeQuietly(ServerSocket serverSocket)</li>
 * </ul>
 *
 * The tests cover normal operation, null arguments, and edge cases where
 * {@code IOException} is thrown during close.
 */
public class CloseUtilTest {

    /** Helper Closeable that records whether close() was invoked. */
    private static class RecordingCloseable implements Closeable {
        boolean closed = false;
        @Override
        public void close() throws IOException {
            closed = true;
        }
    }

    /** Helper Closeable that always throws an IOException on close(). */
    private static class ThrowingCloseable implements Closeable {
        @Override
        public void close() throws IOException {
            throw new IOException("forced exception");
        }
    }

    /* -------------------------------------------------------
     * Tests for closeQuietly(Closeable)
     * ------------------------------------------------------- */

    @Test
    public void testCloseQuietlyCloseable_Normal() throws IOException {
        RecordingCloseable rc = new RecordingCloseable();
        assertFalse("Should not be closed before invocation", rc.closed);
        CloseUtil.closeQuietly(rc);
        assertTrue("Closeable should have been closed", rc.closed);
    }

    @Test
    public void testCloseQuietlyCloseable_Null() {
        // Should simply return without throwing any exception
        CloseUtil.closeQuietly((Closeable) null);
    }

    @Test
    public void testCloseQuietlyCloseable_ThrowsIOException() {
        // The method must suppress the IOException, not propagate it
        ThrowingCloseable tc = new ThrowingCloseable();
        try {
            CloseUtil.closeQuietly(tc);
        } catch (Exception e) {
            fail("closeQuietly should suppress IOException, but propagated: " + e);
        }
        // No further assertions needed – successful completion means suppression worked
    }

    /* -------------------------------------------------------
     * Tests for closeQuietly(Socket)
     * ------------------------------------------------------- */

    @Test
    public void testCloseQuietlySocket_Normal() throws IOException {
        Socket socket = new Socket(); // unconnected socket; close() is safe
        assertFalse("Socket should be open initially", socket.isClosed());
        CloseUtil.closeQuietly(socket);
        assertTrue("Socket should be closed after closeQuietly", socket.isClosed());
    }

    @Test
    public void testCloseQuietlySocket_Null() {
        // Should safely ignore null
        CloseUtil.closeQuietly((Socket) null);
    }

    @Test
    public void testCloseQuietlySocket_AlreadyClosed() throws IOException {
        Socket socket = new Socket();
        socket.close(); // explicit close
        assertTrue("Socket should be closed before invoking closeQuietly", socket.isClosed());
        // Invoking closeQuietly on an already‑closed socket must not throw
        CloseUtil.closeQuietly(socket);
        assertTrue("Socket remains closed after closeQuietly", socket.isClosed());
    }

    /* -------------------------------------------------------
     * Tests for closeQuietly(ServerSocket)
     * ------------------------------------------------------- */

    @Test
    public void testCloseQuietlyServerSocket_Normal() throws IOException {
        ServerSocket serverSocket = new ServerSocket(0); // bind to any free port
        assertFalse("ServerSocket should be open initially", serverSocket.isClosed());
        CloseUtil.closeQuietly(serverSocket);
        assertTrue("ServerSocket should be closed after closeQuietly", serverSocket.isClosed());
    }

    @Test
    public void testCloseQuietlyServerSocket_Null() {
        // Null argument must be ignored without exception
        CloseUtil.closeQuietly((ServerSocket) null);
    }

    @Test
    public void testCloseQuietlyServerSocket_AlreadyClosed() throws IOException {
        ServerSocket serverSocket = new ServerSocket(0);
        serverSocket.close(); // close it explicitly
        assertTrue("ServerSocket should be closed before invoking closeQuietly", serverSocket.isClosed());
        // Second closeQuietly must not throw
        CloseUtil.closeQuietly(serverSocket);
        assertTrue("ServerSocket remains closed after second closeQuietly", serverSocket.isClosed());
    }
}
