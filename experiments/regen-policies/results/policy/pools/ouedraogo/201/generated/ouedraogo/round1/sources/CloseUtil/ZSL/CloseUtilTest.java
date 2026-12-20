package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.Closeable;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Unit tests for {@link CloseUtil}.
 *
 * The tests cover:
 * <ul>
 *   <li>Handling of {@code null} arguments.</li>
 *   <li>Successful closing of resources.</li>
 *   <li>Suppression of {@link IOException} thrown by the {@code close()} methods.</li>
 * </ul>
 */
public class CloseUtilTest {

    /* --------------------------------------------------------------------- */
    /*  Tests for closeQuietly(Closeable)                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void closeQuietly_Closeable_NullArgumentDoesNothing() {
        // Should not throw any exception
        CloseUtil.closeQuietly((Closeable) null);
    }

    @Test
    public void closeQuietly_Closeable_NormalCloseIsInvoked() throws IOException {
        TestCloseable closeable = new TestCloseable();
        assertFalse("close() should not have been called yet", closeable.isClosed());

        CloseUtil.closeQuietly(closeable);

        assertTrue("close() should have been called", closeable.isClosed());
    }

    @Test
    public void closeQuietly_Closeable_IOExceptionIsSuppressed() {
        IOExceptionThrowingCloseable closeable = new IOExceptionThrowingCloseable();
        // No exception should escape the utility method
        CloseUtil.closeQuietly(closeable);
        // The flag indicates that close() was attempted
        assertTrue("close() should have been attempted", closeable.isCloseAttempted());
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for closeQuietly(Socket)                                       */
    /* --------------------------------------------------------------------- */

    @Test
    public void closeQuietly_Socket_NullArgumentDoesNothing() {
        CloseUtil.closeQuietly((Socket) null);
    }

    @Test
    public void closeQuietly_Socket_NormalCloseIsInvoked() throws IOException {
        // An unconnected socket can be created without network activity
        Socket socket = new Socket();
        assertFalse("Socket should be open initially", socket.isClosed());

        CloseUtil.closeQuietly(socket);

        assertTrue("Socket should be closed after closeQuietly", socket.isClosed());
    }

    @Test
    public void closeQuietly_Socket_IOExceptionIsSuppressed() {
        // Use a subclass that throws IOException from close()
        Socket socket = new IOExceptionThrowingSocket();
        // No exception should propagate
        CloseUtil.closeQuietly(socket);
        // The subclass records that close() was called
        assertTrue("close() should have been attempted on the socket", ((IOExceptionThrowingSocket) socket).isCloseAttempted());
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for closeQuietly(ServerSocket)                                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void closeQuietly_ServerSocket_NullArgumentDoesNothing() {
        CloseUtil.closeQuietly((ServerSocket) null);
    }

    @Test
    public void closeQuietly_ServerSocket_NormalCloseIsInvoked() throws IOException {
        // Bind to an arbitrary free port (port 0) – the OS will allocate one.
        ServerSocket serverSocket = new ServerSocket(0);
        assertFalse("ServerSocket should be open initially", serverSocket.isClosed());

        CloseUtil.closeQuietly(serverSocket);

        assertTrue("ServerSocket should be closed after closeQuietly", serverSocket.isClosed());
    }

    @Test
    public void closeQuietly_ServerSocket_IOExceptionIsSuppressed() {
        ServerSocket serverSocket = new IOExceptionThrowingServerSocket();
        // No exception should escape the utility method
        CloseUtil.closeQuietly(serverSocket);
        // Verify that close() was attempted
        assertTrue("close() should have been attempted on the ServerSocket",
                ((IOExceptionThrowingServerSocket) serverSocket).isCloseAttempted());
    }

    /* --------------------------------------------------------------------- */
    /*  Helper classes used by the tests                                    */
    /* --------------------------------------------------------------------- */

    /**
     * Simple {@link Closeable} implementation that records whether {@code close()}
     * has been called.
     */
    private static class TestCloseable implements Closeable {
        private boolean closed = false;

        @Override
        public void close() {
            closed = true;
        }

        boolean isClosed() {
            return closed;
        }
    }

    /**
     * {@link Closeable} that always throws an {@link IOException} when {@code close()}
     * is invoked. Used to verify that {@code closeQuietly} suppresses the exception.
     */
    private static class IOExceptionThrowingCloseable implements Closeable {
        private boolean closeAttempted = false;

        @Override
        public void close() throws IOException {
            closeAttempted = true;
            throw new IOException("Simulated IOException from Closeable");
        }

        boolean isCloseAttempted() {
            return closeAttempted;
        }
    }

    /**
     * {@link Socket} subclass that throws an {@link IOException} from
     * {@code close()}. This allows us to test the exception‑suppressing behaviour
     * without using a mocking framework.
     */
    private static class IOExceptionThrowingSocket extends Socket {
        private boolean closeAttempted = false;

        @Override
        public void close() throws IOException {
            closeAttempted = true;
            throw new IOException("Simulated IOException from Socket");
        }

        boolean isCloseAttempted() {
            return closeAttempted;
        }
    }

    /**
     * {@link ServerSocket} subclass that throws an {@link IOException} from
     * {@code close()}. Used for the same purpose as {@link IOExceptionThrowingSocket}.
     */
    private static class IOExceptionThrowingServerSocket extends ServerSocket {
        private boolean closeAttempted = false;

        IOExceptionThrowingServerSocket() throws IOException {
            // Bind to an arbitrary free port to satisfy the superclass constructor.
            super(0);
        }

        @Override
        public void close() throws IOException {
            closeAttempted = true;
            throw new IOException("Simulated IOException from ServerSocket");
        }

        boolean isCloseAttempted() {
            return closeAttempted;
        }
    }
}
