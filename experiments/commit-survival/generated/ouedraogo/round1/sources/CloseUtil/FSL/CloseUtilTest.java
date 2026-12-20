package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.Closeable;
import java.io.IOException;
import java.io.ByteArrayInputStream;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Comprehensive tests for {@link CloseUtil}.
 *
 * The tests cover:
 * <ul>
 *   <li>Null arguments – method should simply return without throwing.</li>
 *   <li>Normal successful close – the underlying resource is closed.</li>
 *   <li>IOException during close – the exception must be suppressed.</li>
 * </ul>
 *
 * No external mocking frameworks are used; custom helper classes are defined
 * inside the test file to simulate failure scenarios.
 */
public class CloseUtilTest {

    /*** Helper types ***/

    /** A {@link Closeable} whose {@code close()} always throws an {@link IOException}. */
    private static class FailingCloseable implements Closeable {
        @Override
        public void close() throws IOException {
            throw new IOException("simulated failure");
        }
    }

    /** A {@link Socket} that throws an {@link IOException} when {@code close()} is invoked. */
    private static class FailingSocket extends Socket {
        @Override
        public void close() throws IOException {
            throw new IOException("simulated socket failure");
        }
    }

    /** A {@link ServerSocket} that throws an {@link IOException} when {@code close()} is invoked. */
    private static class FailingServerSocket extends ServerSocket {
        public FailingServerSocket() throws IOException {
            // bind to an arbitrary free port (0) to keep the constructor happy
            super(0);
        }

        @Override
        public void close() throws IOException {
            throw new IOException("simulated server socket failure");
        }
    }

    /*** Tests for closeQuietly(Closeable) ***/

    @Test
    public void testCloseQuietlyCloseable_Null() {
        // Should simply return without throwing any exception
        CloseUtil.closeQuietly((Closeable) null);
        // No assertion needed – test passes if no exception is thrown
    }

    @Test
    public void testCloseQuietlyCloseable_Success() throws IOException {
        // ByteArrayInputStream implements Closeable and its close never throws
        ByteArrayInputStream bais = new ByteArrayInputStream(new byte[] {1, 2, 3});
        CloseUtil.closeQuietly(bais);
        // After close, further reads return -1 (EOF) – this proves close was executed
        assertEquals(-1, bais.read());
    }

    @Test
    public void testCloseQuietlyCloseable_IOExceptionSuppressed() {
        Closeable failing = new FailingCloseable();
        // The method must swallow the IOException; the test succeeds if no exception propagates
        CloseUtil.closeQuietly(failing);
    }

    /*** Tests for closeQuietly(Socket) ***/

    @Test
    public void testCloseQuietlySocket_Null() {
        CloseUtil.closeQuietly((Socket) null);
        // No exception expected
    }

    @Test
    public void testCloseQuietlySocket_Success() throws IOException {
        // Create an unconnected socket – it can be closed without any side‑effects
        Socket socket = new Socket();
        CloseUtil.closeQuietly(socket);
        // Verify that the socket reports being closed
        assertTrue(socket.isClosed());
    }

    @Test
    public void testCloseQuietlySocket_IOExceptionSuppressed() {
        Socket failingSocket = new FailingSocket();
        // The utility must swallow the IOException thrown by close()
        CloseUtil.closeQuietly(failingSocket);
        // No further assertions – absence of exception is the success condition
    }

    /*** Tests for closeQuietly(ServerSocket) ***/

    @Test
    public void testCloseQuietlyServerSocket_Null() {
        CloseUtil.closeQuietly((ServerSocket) null);
        // No exception expected
    }

    @Test
    public void testCloseQuietlyServerSocket_Success() throws IOException {
        // Bind to an automatically allocated port (0) – no client needed
        ServerSocket serverSocket = new ServerSocket(0);
        int port = serverSocket.getLocalPort(); // just to ensure binding succeeded
        assertTrue(port > 0);
        CloseUtil.closeQuietly(serverSocket);
        // After close, attempting to accept must throw a SocketException
        try {
            serverSocket.accept();
            fail("Expected IOException after server socket is closed");
        } catch (IOException expected) {
            // Expected path
        }
    }

    @Test
    public void testCloseQuietlyServerSocket_IOExceptionSuppressed() throws IOException {
        // The custom subclass throws on close; the utility must suppress it
        ServerSocket failingServerSocket = new FailingServerSocket();
        CloseUtil.closeQuietly(failingServerSocket);
        // No exception should propagate
    }
}
