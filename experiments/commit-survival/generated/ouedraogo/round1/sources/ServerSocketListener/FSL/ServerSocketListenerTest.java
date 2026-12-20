package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketAddress;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class ServerSocketListenerTest {

    /**
     * Simple {@link Client} implementation used only for the purpose of the tests.
     */
    private static class TestClient implements Client {
        private final Socket socket;
        private final String id;

        TestClient(String id, Socket socket) {
            this.id = id;
            this.socket = socket;
        }

        @Override
        public void run() {
            // no‑op for test
        }

        @Override
        public void stop() {
            // no‑op for test
        }

        @Override
        public void close() throws IOException {
            socket.close();
        }

        String getId() {
            return id;
        }

        Socket getSocket() {
            return socket;
        }
    }

    /**
     * Concrete {@link ServerSocketListener} used in the tests. It captures the
     * arguments passed to {@code createClient} so that they can be asserted.
     */
    private static class TestListener extends ServerSocketListener<TestClient> {
        private String capturedId;
        private Socket capturedSocket;

        TestListener(ServerSocket serverSocket) {
            super(serverSocket);
        }

        @Override
        protected TestClient createClient(String id, Socket socket) throws IOException {
            this.capturedId = id;
            this.capturedSocket = socket;
            return new TestClient(id, socket);
        }

        String getCapturedId() {
            return capturedId;
        }

        Socket getCapturedSocket() {
            return capturedSocket;
        }
    }

    /**
     * Helper that removes the leading '/' (if present) from a {@link SocketAddress}
     * string – this mirrors the private {@code socketAddressToString} logic.
     */
    private static String stripLeadingSlash(String s) {
        int i = s.indexOf('/');
        return (i >= 0) ? s.substring(i + 1) : s;
    }

    @Test
    public void testAcceptClientReturnsClientWithCorrectIdAndSocket() throws Exception {
        // Arrange – a real server socket bound to an OS‑chosen free port
        try (ServerSocket serverSocket = new ServerSocket(0)) {
            TestListener listener = new TestListener(serverSocket);

            // Use a latch to make sure the client connects after the listener is ready
            CountDownLatch clientConnected = new CountDownLatch(1);
            Thread clientThread = new Thread(() -> {
                try (Socket client = new Socket()) {
                    client.connect(new InetSocketAddress(InetAddress.getLocalHost(), serverSocket.getLocalPort()));
                    clientConnected.countDown(); // signal that the connection has been made
                    // keep the socket open long enough for the accept to return
                    Thread.sleep(200);
                } catch (Exception ignored) {
                }
            });
            clientThread.start();

            // Act
            TestClient client = listener.acceptClient();

            // Wait for the client thread to finish its connection attempt
            assertTrue("client should have connected", clientConnected.await(2, TimeUnit.SECONDS));

            // Assert – the listener captured the same id and socket that were used to create the client
            String expectedId = stripLeadingSlash(client.getSocket().getRemoteSocketAddress().toString());
            assertEquals("client id must be derived from remote socket address", expectedId, listener.getCapturedId());
            assertSame("socket instance must be the one passed to createClient", client.getSocket(), listener.getCapturedSocket());

            // Cleanup
            client.close();
            clientThread.join();
        }
    }

    @Test
    public void testCloseInvokesCloseQuietlyOnServerSocket() throws Exception {
        // A ServerSocket subclass that records whether close() was invoked
        class SpyServerSocket extends ServerSocket {
            boolean closeCalled = false;

            SpyServerSocket() throws IOException {
                super(0);
            }

            @Override
            public void close() throws IOException {
                closeCalled = true;
                super.close();
            }
        }

        SpyServerSocket spySocket = new SpyServerSocket();
        TestListener listener = new TestListener(spySocket);

        // Act
        listener.close();

        // Assert
        assertTrue("close() should have been delegated to ServerSocket", spySocket.closeCalled);
    }

    @Test
    public void testToStringReturnsLocalAddressString() throws Exception {
        try (ServerSocket serverSocket = new ServerSocket(0)) {
            TestListener listener = new TestListener(serverSocket);

            String expected = stripLeadingSlash(serverSocket.getLocalSocketAddress().toString());
            assertEquals("toString() must return the formatted local address", expected, listener.toString());
        }
    }

    @Test
    public void testSocketAddressToStringHandlesAddressWithoutSlash() throws Exception {
        // Create a dummy SocketAddress whose toString() does not contain a slash
        SocketAddress address = new SocketAddress() {
            @Override
            public String toString() {
                return "myhost:1234";
            }
        };

        // Use reflection to access the private method
        java.lang.reflect.Method method = ServerSocketListener.class.getDeclaredMethod("socketAddressToString", SocketAddress.class);
        method.setAccessible(true);
        // We need an instance of a concrete subclass to invoke the method on
        ServerSocket dummyServerSocket = new ServerSocket(0);
        TestListener listener = new TestListener(dummyServerSocket);
        String result = (String) method.invoke(listener, address);

        assertEquals("method should return the original string when no '/' is present", "myhost:1234", result);
        dummyServerSocket.close();
    }

    @Test
    public void testAcceptClientPropagatesIOExceptionWhenServerSocketClosed() throws Exception {
        ServerSocket serverSocket = new ServerSocket(0);
        serverSocket.close(); // closing immediately forces accept() to throw
        TestListener listener = new TestListener(serverSocket);

        try {
            listener.acceptClient();
            fail("Expected IOException because the underlying ServerSocket is closed");
        } catch (IOException e) {
            // Expected path
        }
    }
}
