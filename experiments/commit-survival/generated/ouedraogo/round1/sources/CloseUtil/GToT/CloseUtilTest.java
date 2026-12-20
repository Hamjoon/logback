package ch.qos.logback.core.util;

import org.junit.Test;

import java.io.Closeable;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

import static org.junit.Assert.*;

public class CloseUtilTest {

    /* --------------------------------------------------------------
     *  Helper classes to provoke IOException on close()
     * -------------------------------------------------------------- */

    /** A Closeable whose close() always throws IOException. */
    private static class BadCloseable implements Closeable {
        @Override
        public void close() throws IOException {
            throw new IOException("forced");
        }
    }

    /** A Socket subclass whose close() always throws IOException. */
    private static class BadSocket extends Socket {
        @Override
        public void close() throws IOException {
            throw new IOException("forced");
        }
    }

    /** A ServerSocket subclass whose close() always throws IOException. */
    private static class BadServerSocket extends ServerSocket {
        BadServerSocket() throws IOException {
            // bind to an arbitrary free port
            super(0);
        }

        @Override
        public void close() throws IOException {
            throw new IOException("forced");
        }
    }

    /* --------------------------------------------------------------
     *  Tests for closeQuietly(Closeable)
     * -------------------------------------------------------------- */

    @Test
    public void closeQuietly_Closeable_Null() {
        // should simply return without throwing
        CloseUtil.closeQuietly((Closeable) null);
    }

    @Test
    public void closeQuietly_Closeable_Normal() throws IOException {
        final boolean[] closed = {false};
        Closeable good = new Closeable() {
            @Override
            public void close() {
                closed[0] = true;
            }
        };

        CloseUtil.closeQuietly(good);
        assertTrue("Closeable should have been closed", closed[0]);
    }

    @Test
    public void closeQuietly_Closeable_AlreadyClosed() throws IOException {
        final boolean[] closed = {false};
        Closeable good = new Closeable() {
            @Override
            public void close() {
                closed[0] = true;
            }
        };

        // first close
        CloseUtil.closeQuietly(good);
        // second close – should be a no‑op but must not throw
        CloseUtil.closeQuietly(good);
        assertTrue("Closeable should have been closed at least once", closed[0]);
    }

    @Test
    public void closeQuietly_Closeable_Exception() {
        Closeable bad = new BadCloseable();
        // The IOException must be suppressed – the test passes if no exception propagates
        CloseUtil.closeQuietly(bad);
    }

    /* --------------------------------------------------------------
     *  Tests for closeQuietly(Socket)
     * -------------------------------------------------------------- */

    @Test
    public void closeQuietly_Socket_Null() {
        CloseUtil.closeQuietly((Socket) null);
    }

    @Test
    public void closeQuietly_Socket_Normal() throws IOException {
        Socket socket = new Socket(); // unconnected socket
        assertFalse("Socket should start open", socket.isClosed());

        CloseUtil.closeQuietly(socket);
        assertTrue("Socket should be closed after closeQuietly", socket.isClosed());
    }

    @Test
    public void closeQuietly_Socket_AlreadyClosed() throws IOException {
        Socket socket = new Socket();
        socket.close(); // close first time
        assertTrue("Socket should be closed", socket.isClosed());

        // second call must not throw
        CloseUtil.closeQuietly(socket);
        assertTrue("Socket should remain closed", socket.isClosed());
    }

    @Test
    public void closeQuietly_Socket_Exception() {
        Socket badSocket = new BadSocket();
        // No exception should escape the utility method
        CloseUtil.closeQuietly(badSocket);
    }

    /* --------------------------------------------------------------
     *  Tests for closeQuietly(ServerSocket)
     * -------------------------------------------------------------- */

    @Test
    public void closeQuietly_ServerSocket_Null() {
        CloseUtil.closeQuietly((ServerSocket) null);
    }

    @Test
    public void closeQuietly_ServerSocket_Normal() throws IOException {
        ServerSocket serverSocket = new ServerSocket(0); // bind to any free port
        assertFalse("ServerSocket should start open", serverSocket.isClosed());

        CloseUtil.closeQuietly(serverSocket);
        assertTrue("ServerSocket should be closed after closeQuietly", serverSocket.isClosed());
    }

    @Test
    public void closeQuietly_ServerSocket_AlreadyClosed() throws IOException {
        ServerSocket serverSocket = new ServerSocket(0);
        serverSocket.close();
        assertTrue("ServerSocket should be closed", serverSocket.isClosed());

        // second call must not throw
        CloseUtil.closeQuietly(serverSocket);
        assertTrue("ServerSocket should remain closed", serverSocket.isClosed());
    }

    @Test
    public void closeQuietly_ServerSocket_Exception() throws IOException {
        BadServerSocket badServerSocket = new BadServerSocket();
        // The IOException thrown by close() must be suppressed
        CloseUtil.closeQuietly(badServerSocket);
    }
}
