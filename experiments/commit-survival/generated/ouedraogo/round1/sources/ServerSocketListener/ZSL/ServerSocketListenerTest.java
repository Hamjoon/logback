package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import org.junit.After;
import org.junit.Before;
import org.mockito.Mockito;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketAddress;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ServerSocketListenerTest {

    /** Simple {@link Client} implementation used only for testing. */
    private static class TestClient implements Client {
        private final String id;
        private final Socket socket;

        TestClient(String id, Socket socket) {
            this.id = id;
            this.socket = socket;
        }

        String getId() {
            return id;
        }

        Socket getSocket() {
            return socket;
        }
    }

    /** Concrete listener that creates {@link TestClient} instances. */
    private static class TestServerSocketListener extends ServerSocketListener<TestClient> {

        TestServerSocketListener(ServerSocket serverSocket) {
            super(serverSocket);
        }

        @Override
        protected TestClient createClient(String id, Socket socket) throws IOException {
            return new TestClient(id, socket);
        }
    }

    /** Helper that strips a leading '/' from a socket address string, mirroring the private logic. */
    private static String stripLeadingSlash(String s) {
        if (s != null && s.startsWith("/")) {
            return s.substring(1);
        }
        return s;
    }

    /** --------------------------------------------------------------------- *
     *  Test: acceptClient() returns a client whose id matches the remote address
     *  and whose socket is the one returned by ServerSocket.accept().
     *  --------------------------------------------------------------------- */
    @Test
    public void acceptClient_returnsClientWithCorrectIdAndSocket() throws Exception {
        // Bind a real ServerSocket to an arbitrary free port.
        ServerSocket serverSocket = new ServerSocket(0);
        int port = serverSocket.getLocalPort();

        TestServerSocketListener listener = new TestServerSocketListener(serverSocket);

        // Start a client that connects to the server socket.
        Thread connector = new Thread(() -> {
            try (Socket ignored = new Socket("127.0.0.1", port)) {
                // Connection is established; we close immediately – the server side socket stays open.
            } catch (IOException e) {
                // In a test environment we simply ignore failures – they will surface as test failures.
            }
        });
        connector.start();

        // Accept the incoming connection.
        TestClient client = listener.acceptClient();

        // Verify that the client id is the remote address without a leading '/'.
        Socket acceptedSocket = client.getSocket();
        String expectedId = stripLeadingSlash(acceptedSocket.getRemoteSocketAddress().toString());
        assertEquals("Client id should be remote address without leading slash", expectedId, client.getId());

        // Verify that the socket returned inside the client is the same instance that accept() gave us.
        assertSame("The socket inside the client should be the one returned by accept()", acceptedSocket, client.getSocket());

        // Clean‑up
        acceptedSocket.close();
        listener.close();
        connector.join(); // ensure the connector thread has finished
    }

    /** --------------------------------------------------------------------- *
     *  Test: close() delegates to CloseUtil and really closes the underlying
     *  ServerSocket.
     *  --------------------------------------------------------------------- */
    @Test
    public void close_closesUnderlyingServerSocket() throws Exception {
        ServerSocket serverSocket = new ServerSocket(0);
        assertFalse("ServerSocket should be open before close()", serverSocket.isClosed());

        TestServerSocketListener listener = new TestServerSocketListener(serverSocket);
        listener.close();

        assertTrue("ServerSocket must be closed after listener.close()", serverSocket.isClosed());
    }

    /** --------------------------------------------------------------------- *
     *  Test: toString() returns the local address without a leading '/'.
     *  --------------------------------------------------------------------- */
    @Test
    public void toString_stripsLeadingSlashFromLocalAddress() throws Exception {
        ServerSocket serverSocket = new ServerSocket(0);
        TestServerSocketListener listener = new TestServerSocketListener(serverSocket);

        String raw = serverSocket.getLocalSocketAddress().toString(); // e.g. "/127.0.0.1:12345"
        String expected = stripLeadingSlash(raw);
        assertEquals("toString() should return the local address without leading slash",
                expected, listener.toString());

        listener.close();
    }

    /** --------------------------------------------------------------------- *
     *  Test: toString() works correctly when the address string does not contain
     *  a '/' character at all (the private helper should leave it untouched).
     *  --------------------------------------------------------------------- */
    @Test
    public void toString_handlesAddressWithoutSlash() {
        // Create a mock ServerSocket that returns a custom SocketAddress whose
        // toString() does NOT contain a '/'.
        ServerSocket mockServerSocket = Mockito.mock(ServerSocket.class);
        SocketAddress dummyAddress = new SocketAddress() {
            @Override
            public String toString() {
                return "myhost:9999";
            }
        };
        Mockito.when(mockServerSocket.getLocalSocketAddress()).thenReturn(dummyAddress);

        TestServerSocketListener listener = new TestServerSocketListener(mockServerSocket);
        assertEquals("toString() should return the address unchanged when no '/' is present",
                "myhost:9999", listener.toString());

        // No need to close the mock; close() will just invoke CloseUtil which safely
        // handles a null/closed mock.
        listener.close();
    }
}
