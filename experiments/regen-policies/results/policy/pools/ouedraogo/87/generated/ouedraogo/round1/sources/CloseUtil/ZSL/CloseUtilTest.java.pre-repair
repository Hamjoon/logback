package ch.qos.logback.core.util;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import java.io.Closeable;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import static org.junit.Assert.*;

public class CloseUtilTest {

    /*--------------------------------------------------------------
     *  Tests for closeQuietly(Closeable)
     *-------------------------------------------------------------*/

    /** A simple Closeable that records whether close() was invoked. */
    private static class RecordingCloseable implements Closeable {
        boolean closed = false;
        @Override
        public void close() throws IOException {
            closed = true;
        }
    }

    /** A Closeable that always throws an IOException when closed. */
    private static class ThrowingCloseable implements Closeable {
        @Override
        public void close() throws IOException {
            throw new IOException("forced exception");
        }
    }

    @Test
    public void closeQuietlyCloseable_NullDoesNothing() {
        // should simply return without throwing any exception
        CloseUtil.closeQuietly((Closeable) null);
    }

    @Test
    public void closeQuietlyCloseable_NormalCloseIsInvoked() {
        RecordingCloseable rc = new RecordingCloseable();
        assertFalse("pre‑condition: not closed", rc.closed);
        CloseUtil.closeQuietly(rc);
        assertTrue("close() should have been called", rc.closed);
    }

    @Test
    public void closeQuietlyCloseable_IOExceptionIsSuppressed() {
        ThrowingCloseable tc = new ThrowingCloseable();
        // The method must not propagate the IOException
        CloseUtil.closeQuietly(tc);
        // No state to verify; the absence of an exception is the success criterion
    }

    /*--------------------------------------------------------------
     *  Tests for closeQuietly(Socket)
     *-------------------------------------------------------------*/

    /** A Socket subclass that throws IOException on close(). */
    private static class ThrowingSocket extends Socket {
        @Override
        public void close() throws IOException {
            throw new IOException("forced socket exception");
        }
    }

    @Test
    public void closeQuietlySocket_NullDoesNothing() {
        CloseUtil.closeQuietly((Socket) null);
    }

    @Test
    public void closeQuietlySocket_NormalCloseClosesSocket() throws IOException {
        // Create a server socket listening on an arbitrary free port
        try (ServerSocket server = new ServerSocket(0)) {
            int port = server.getLocalPort();

            // Connect a client socket to the server
            Socket client = new Socket("localhost", port);
            assertFalse("socket should be open before closeQuietly", client.isClosed());

            // Invoke the utility method
            CloseUtil.closeQuietly(client);

            // Verify that the socket is now closed
            assertTrue("socket should be closed after closeQuietly", client.isClosed());
        }
    }

    @Test
    public void closeQuietlySocket_IOExceptionIsSuppressed() {
        Socket throwingSocket = new ThrowingSocket();
        // The utility must swallow the IOException
        CloseUtil.closeQuietly(throwingSocket);
        // No exception means success
    }

    /*--------------------------------------------------------------
     *  Tests for closeQuietly(ServerSocket)
     *-------------------------------------------------------------*/

    /** A ServerSocket subclass that throws IOException on close(). */
    private static class ThrowingServerSocket extends ServerSocket {
        public ThrowingServerSocket() throws IOException {
            super(0); // bind to an arbitrary free port
        }
        @Override
        public void close() throws IOException {
            throw new IOException("forced server socket exception");
        }
    }

    @Test
    public void closeQuietlyServerSocket_NullDoesNothing() {
        CloseUtil.closeQuietly((ServerSocket) null);
    }

    @Test
    public void closeQuietlyServerSocket_NormalCloseClosesServerSocket() throws IOException {
        ServerSocket server = new ServerSocket(0); // allocate a free port
        assertFalse("server socket should be open before closeQuietly", server.isClosed());

        CloseUtil.closeQuietly(server);

        assertTrue("server socket should be closed after closeQuietly", server.isClosed());
    }

    @Test
    public void closeQuietlyServerSocket_IOExceptionIsSuppressed() throws IOException {
        // Construct the throwing subclass; its constructor already opened a socket
        ServerSocket throwingServer = new ThrowingServerSocket();
        // The utility must swallow the IOException thrown from close()
        CloseUtil.closeQuietly(throwingServer);
        // No exception = success
    }
}
