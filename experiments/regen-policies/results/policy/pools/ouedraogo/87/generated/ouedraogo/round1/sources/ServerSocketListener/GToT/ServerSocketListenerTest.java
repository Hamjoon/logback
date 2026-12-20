package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ServerSocketListenerTest {

    /*** Helper concrete client implementation ***/
    private static class DummyClient implements Client {
        private final String id;
        private final Socket socket;

        DummyClient(String id, Socket socket) {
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

    /*** Helper concrete listener used for testing ***/
    private static class TestListener extends ServerSocketListener<DummyClient> {

        TestListener(ServerSocket serverSocket) {
            super(serverSocket);
        }

        @Override
        protected DummyClient createClient(String id, Socket socket) throws IOException {
            return new DummyClient(id, socket);
        }
    }

    private ServerSocket serverSocket;
    private TestListener listener;

    @Before
    public void setUp() throws IOException {
        // bind to an automatically allocated free port
        serverSocket = new ServerSocket(0);
        listener = new TestListener(serverSocket);
    }

    @After
    public void tearDown() {
        // ensure resources are released even if a test fails
        listener.close();
    }

    /*** 1. Basic functionality of acceptClient() ***/
    @Test
    public void acceptClient_returnsClientWithCorrectId() throws Exception {
        // Start a client thread that connects to the server socket
        Thread clientThread = new Thread(() -> {
            try (Socket s = new Socket()) {
                s.connect(new InetSocketAddress("127.0.0.1", serverSocket.getLocalPort()));
                // keep the socket open long enough for acceptClient() to return
                Thread.sleep(200);
            } catch (Exception ignored) {
            }
        });
        clientThread.start();

        // accept the connection
        DummyClient client = listener.acceptClient();

        // verify that the client object is not null and contains the expected id
        assertNotNull(client);
        String expectedId = socketAddressToString(client.getSocket().getRemoteSocketAddress());
        assertEquals(expectedId, client.getId());

        clientThread.join();
    }

    /*** 2. acceptClient() when the underlying ServerSocket is closed – expect IOException ***/
    @Test(expected = IOException.class)
    public void acceptClient_throwsIOExceptionWhenServerSocketClosed() throws Exception {
        // close the server socket to force accept() to fail
        serverSocket.close();

        // this should throw IOException
        listener.acceptClient();
    }

    /*** 3. close() should close the underlying ServerSocket quietly ***/
    @Test
    public void close_closesUnderlyingServerSocket() {
        assertFalse(serverSocket.isClosed());

        listener.close();

        assertTrue(serverSocket.isClosed());
    }

    /*** 4. toString() returns the local address without a leading '/' ***/
    @Test
    public void toString_returnsLocalAddressWithoutSlash() {
        String toStringResult = listener.toString();

        // The ServerSocket's local address string may start with a slash (e.g. "/127.0.0.1:12345")
        String raw = serverSocket.getLocalSocketAddress().toString();
        String expected = raw.startsWith("/") ? raw.substring(1) : raw;

        assertEquals(expected, toStringResult);
    }

    /*** 5. Edge case: socketAddressToString handles an address without a '/' character ***/
    @Test
    public void socketAddressToString_handlesAddressWithoutSlash() throws Exception {
        // Use a custom SocketAddress that returns a string without a slash
        SocketAddressWithoutSlash customAddress = new SocketAddressWithoutSlash("customHost:9999");
        // Use reflection to invoke the private method
        java.lang.reflect.Method method = ServerSocketListener.class
                .getDeclaredMethod("socketAddressToString", SocketAddress.class);
        method.setAccessible(true);
        String result = (String) method.invoke(listener, customAddress);
        assertEquals("customHost:9999", result);
    }

    /*** Helper class to simulate a SocketAddress without a '/' character ***/
    private static class SocketAddressWithoutSlash extends java.net.SocketAddress {
        private final String representation;

        SocketAddressWithoutSlash(String representation) {
            this.representation = representation;
        }

        @Override
        public String toString() {
            return representation;
        }
    }

    /*** Utility method mirroring the private implementation for test validation ***/
    private static String socketAddressToString(java.net.SocketAddress address) {
        String addr = address.toString();
        int i = addr.indexOf('/');
        if (i >= 0) {
            addr = addr.substring(i + 1);
        }
        return addr;
    }
}
