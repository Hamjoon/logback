package ch.qos.logback.core.util;

import org.junit.Test;
import java.io.Closeable;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link CloseUtil}.
 *
 * <p>The test class covers:
 * <ul>
 *   <li>All public overloads of {@code closeQuietly}</li>
 *   <li>Typical usage (normal close)</li>
 *   <li>Null arguments (should be ignored)</li>
 *   <li>Resources that throw {@link IOException} on {@code close}</li>
 *   <li>Verification that the {@code close} operation was attempted</li>
 * </ul>
 *
 * <p>No external mocking frameworks are used – the tests rely only on real
 * JDK classes and small anonymous / local subclasses defined in the test file,
 * which is permitted by the exercise constraints.</p>
 */
public class CloseUtilTest {

    /* -----------------------------------------------------------
     *  Tests for closeQuietly(Closeable)
     * ----------------------------------------------------------- */

    @Test
    public void closeQuietlyCloseable_nullArgument_isIgnored() {
        // should not throw any exception
        CloseUtil.closeQuietly((Closeable) null);
    }

    @Test
    public void closeQuietlyCloseable_normalClose_isInvoked() throws IOException {
        final boolean[] closed = {false};
        Closeable c = new Closeable() {
            @Override
            public void close() throws IOException {
                closed[0] = true;
            }
        };

        CloseUtil.closeQuietly(c);
        assertTrue("Closeable#close should have been called", closed[0]);
    }

    @Test
    public void closeQuietlyCloseable_ioExceptionIsSuppressed() {
        final boolean[] attempted = {false};
        Closeable c = new Closeable() {
            @Override
            public void close() throws IOException {
                attempted[0] = true;
                throw new IOException("simulated failure");
            }
        };

        // The method must swallow the exception; test passes if no exception propagates
        CloseUtil.closeQuietly(c);
        assertTrue("Closeable#close should have been attempted even though it threw", attempted[0]);
    }

    /* -----------------------------------------------------------
     *  Tests for closeQuietly(Socket)
     * ----------------------------------------------------------- */

    @Test
    public void closeQuietlySocket_nullArgument_isIgnored() {
        CloseUtil.closeQuietly((Socket) null);
    }

    @Test
    public void closeQuietlySocket_normalClose_isClosed() throws IOException {
        // an unconnected socket can be created and closed directly
        Socket socket = new Socket();
        assertFalse("Socket should start as open", socket.isClosed());

        CloseUtil.closeQuietly(socket);
        assertTrue("Socket should be closed after closeQuietly", socket.isClosed());
    }

    @Test
    public void closeQuietlySocket_ioExceptionIsSuppressed() throws IOException {
        // Create a socket subclass that throws IOException on close
        class BadSocket extends Socket {
            private boolean closeAttempted = false;

            @Override
            public void close() throws IOException {
                closeAttempted = true;
                throw new IOException("simulated socket close failure");
            }

            public boolean isCloseAttempted() {
                return closeAttempted;
            }
        }

        BadSocket badSocket = new BadSocket();
        CloseUtil.closeQuietly(badSocket);
        assertTrue("BadSocket#close should have been attempted", badSocket.isCloseAttempted());
        // No exception should have escaped the utility method
    }

    /* -----------------------------------------------------------
     *  Tests for closeQuietly(ServerSocket)
     * ----------------------------------------------------------- */

    @Test
    public void closeQuietlyServerSocket_nullArgument_isIgnored() {
        CloseUtil.closeQuietly((ServerSocket) null);
    }

    @Test
    public void closeQuietlyServerSocket_normalClose_isClosed() throws IOException {
        // Bind to an arbitrary free port (0) and then close
        ServerSocket serverSocket = new ServerSocket(0);
        assertFalse("ServerSocket should start as open", serverSocket.isClosed());

        CloseUtil.closeQuietly(serverSocket);
        assertTrue("ServerSocket should be closed after closeQuietly", serverSocket.isClosed());
    }

    @Test
    public void closeQuietlyServerSocket_ioExceptionIsSuppressed() throws IOException {
        // Subclass ServerSocket to force an IOException on close
        class BadServerSocket extends ServerSocket {
            private boolean closeAttempted = false;

            BadServerSocket() throws IOException {
                super(0);
            }

            @Override
            public void close() throws IOException {
                closeAttempted = true;
                throw new IOException("simulated server socket close failure");
            }

            public boolean isCloseAttempted() {
                return closeAttempted;
            }
        }

        BadServerSocket badServerSocket = new BadServerSocket();
        CloseUtil.closeQuietly(badServerSocket);
        assertTrue("BadServerSocket#close should have been attempted", badServerSocket.isCloseAttempted());
        // Exception is suppressed – test succeeds if no exception propagates
    }
}
