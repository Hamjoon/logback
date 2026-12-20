package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.Closeable;
import java.io.IOException;
import java.io.ByteArrayInputStream;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Test suite for {@link CloseUtil}.
 *
 * Extracted public methods:
 * <ul>
 *   <li>public static void closeQuietly(Closeable closeable)</li>
 *   <li>public static void closeQuietly(Socket socket)</li>
 *   <li>public static void closeQuietly(ServerSocket serverSocket)</li>
 * </ul>
 *
 * The tests cover normal operation, null arguments and the situation where
 * the underlying {@code close()} throws an {@link IOException}.
 */
public class CloseUtilTest {

    /* --------------------------------------------------------------------- */
    /* Helper classes that deliberately throw IOException on close          */
    /* --------------------------------------------------------------------- */

    /** A Closeable whose close() always throws IOException. */
    private static class FailingCloseable implements Closeable {
        @Override
        public void close() throws IOException {
            throw new IOException("forced failure");
        }
    }

    /** A Socket subclass that throws IOException when close() is invoked. */
    private static class FailingSocket extends Socket {
        @Override
        public void close() throws IOException {
            throw new IOException("forced socket failure");
        }
    }

    /** A ServerSocket subclass that throws IOException when close() is invoked. */
    private static class FailingServerSocket extends ServerSocket {
        @Override
        public void close() throws IOException {
            throw new IOException("forced server socket failure");
        }
    }

    /* --------------------------------------------------------------------- */
    /* Tests for closeQuietly(Closeable)                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testCloseQuietly_Closeable_Null() {
        // Should simply return without throwing any exception.
        CloseUtil.closeQuietly((Closeable) null);
    }

    @Test
    public void testCloseQuietly_Closeable_Normal() throws IOException {
        // Use a real Closeable that does not throw.
        ByteArrayInputStream bais = new ByteArrayInputStream(new byte[0]);
        assertFalse("Stream should be open before close", bais.available() == -1);
        CloseUtil.closeQuietly(bais);
        // After close, the stream is considered closed; calling available throws IOException.
        try {
            bais.available();
            fail("Expected IOException after closing the stream");
        } catch (IOException expected) {
            // Expected path
        }
    }

    @Test
    public void testCloseQuietly_Closeable_FailingClose() {
        // The method must swallow the IOException.
        Closeable failing = new FailingCloseable();
        // No exception should propagate.
        CloseUtil.closeQuietly(failing);
    }

    /* --------------------------------------------------------------------- */
    /* Tests for closeQuietly(Socket)                                       */
    /* --------------------------------------------------------------------- */

    @Test
    public void testCloseQuietly_Socket_Null() {
        CloseUtil.closeQuietly((Socket) null);
    }

    @Test
    public void testCloseQuietly_Socket_Normal() throws IOException {
        // Create a real socket bound to an available port.
        Socket socket = new Socket();
        assertFalse("Socket should not be closed initially", socket.isClosed());
        CloseUtil.closeQuietly(socket);
        assertTrue("Socket should be closed after closeQuietly", socket.isClosed());
    }

    @Test
    public void testCloseQuietly_Socket_FailingClose() {
        Socket failingSocket = new FailingSocket();
        // The IOException from close() must be suppressed.
        CloseUtil.closeQuietly(failingSocket);
        // No way to check internal state, just ensure no exception propagated.
    }

    /* --------------------------------------------------------------------- */
    /* Tests for closeQuietly(ServerSocket)                                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void testCloseQuietly_ServerSocket_Null() {
        CloseUtil.closeQuietly((ServerSocket) null);
    }

    @Test
    public void testCloseQuietly_ServerSocket_Normal() throws IOException {
        ServerSocket serverSocket = new ServerSocket(0); // bind to any free port
        assertFalse("ServerSocket should not be closed initially", serverSocket.isClosed());
        CloseUtil.closeQuietly(serverSocket);
        assertTrue("ServerSocket should be closed after closeQuietly", serverSocket.isClosed());
    }

    @Test
    public void testCloseQuietly_ServerSocket_FailingClose() {
        ServerSocket failingServerSocket = null;
        try {
            failingServerSocket = new FailingServerSocket();
        } catch (IOException e) {
            // Constructor of ServerSocket can throw IOException; if it does, the test cannot proceed.
            // In practice, this should not happen for the default constructor.
            fail("Failed to instantiate FailingServerSocket: " + e.getMessage());
        }
        // The IOException from close() must be swallowed.
        CloseUtil.closeQuietly(failingServerSocket);
    }

    /* --------------------------------------------------------------------- */
    /* Additional robustness tests                                          */
    /* --------------------------------------------------------------------- */

    @Test
    public void testCloseQuietly_MultipleCalls_Idempotent_Closeable() {
        Closeable closeable = new ByteArrayInputStream(new byte[0]);
        // First call closes the stream.
        CloseUtil.closeQuietly(closeable);
        // Second call should not throw even though the stream is already closed.
        CloseUtil.closeQuietly(closeable);
    }

    @Test
    public void testCloseQuietly_MultipleCalls_Idempotent_Socket() throws IOException {
        Socket socket = new Socket();
        CloseUtil.closeQuietly(socket);
        // Second invocation must be safe.
        CloseUtil.closeQuietly(socket);
    }

    @Test
    public void testCloseQuietly_MultipleCalls_Idempotent_ServerSocket() throws IOException {
        ServerSocket serverSocket = new ServerSocket(0);
        CloseUtil.closeQuietly(serverSocket);
        // Second invocation must be safe.
        CloseUtil.closeQuietly(serverSocket);
    }
}
