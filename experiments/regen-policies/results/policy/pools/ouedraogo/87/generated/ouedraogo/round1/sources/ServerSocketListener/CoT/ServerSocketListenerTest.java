package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.io.IOException;
import java.lang.reflect.Method;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketAddress;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Unit tests for {@link ServerSocketListener}.
 *
 * The tests use a concrete subclass {@link TestServerSocketListener}
 * that implements the abstract {@code createClient} method.
 * Real {@link ServerSocket} and {@link Socket} instances are used
 * (no Mockito or other mocking frameworks) as required by the
 * instructions.
 */
public class ServerSocketListenerTest {

    /* ---------------------------------------------------------------------- */
    /* Helper types                                                          */
    /* ---------------------------------------------------------------------- */

    /**
     * Minimal {@link Client} implementation used for testing.
     */
    static class DummyClient implements Client {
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

    /**
     * Concrete listener that creates {@link DummyClient} objects.
     */
    static class TestServerSocketListener extends ServerSocketListener<DummyClient> {

        TestServerSocketListener(ServerSocket serverSocket) {
            super(serverSocket);
        }

        @Override
        protected DummyClient createClient(String id, Socket socket) throws IOException {
            // simply wrap the socket in a dummy client
            return new DummyClient(id, socket);
        }
    }

    /**
     * Simple {@link SocketAddress} implementation whose {@code toString()}
     * returns a controllable string. Used for testing the private
     * {@code socketAddressToString} method.
     */
    static class DummySocketAddress extends SocketAddress {
        private final String representation;

        DummySocketAddress(String representation) {
            this.representation = representation;
        }

        @Override
        public String toString() {
            return representation;
        }
    }

    /* ---------------------------------------------------------------------- */
    /* Public methods of ServerSocketListener (extracted)                    */
    /* ---------------------------------------------------------------------- */
    // public T acceptClient() throws IOException
    // public void close()
    // public String toString()

    /* ---------------------------------------------------------------------- */
    /* Basic functionality tests                                             */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testAcceptClientReturnsClientWithCorrectId() throws Exception {
        // arrange – a real server socket bound to an OS‑assigned free port
        try (ServerSocket serverSocket = new ServerSocket(0)) {
            TestServerSocketListener listener = new TestServerSocketListener(serverSocket);

            // act – connect from another thread so that accept() can return
            ExecutorService executor = Executors.newSingleThreadExecutor();
            executor.submit(() -> {
                try (Socket client = new Socket(InetAddress.getLoopbackAddress(),
                        serverSocket.getLocalPort())) {
                    // keep the socket open long enough for acceptClient() to finish
                    Thread.sleep(200);
                } catch (Exception ignored) {
                }
            });

            DummyClient client = listener.acceptClient(); // blocks until the above thread connects

            // assert – the client is not null and the id matches the remote address format
            assertNotNull("acceptClient should return a non‑null client", client);
            String expectedId = client.getSocket().getRemoteSocketAddress().toString();
            // strip leading '/' the same way socketAddressToString does
            int slash = expectedId.indexOf('/');
            if (slash >= 0) {
                expectedId = expectedId.substring(slash + 1);
            }
            assertEquals("client id should be the remote address without leading slash",
                    expectedId, client.getId());

            executor.shutdownNow();
            executor.awaitTermination(1, TimeUnit.SECONDS);
        }
    }

    @Test(expected = IOException.class)
    public void testAcceptClientThrowsIOExceptionWhenServerClosed() throws Exception {
        // arrange – a server socket that is immediately closed
        ServerSocket serverSocket = new ServerSocket(0);
        serverSocket.close(); // now the socket is closed
        TestServerSocketListener listener = new TestServerSocketListener(serverSocket);

        // act – this should throw IOException because the underlying ServerSocket is closed
        listener.acceptClient();
    }

    @Test
    public void testCloseClosesServerSocket() throws Exception {
        // arrange
        ServerSocket serverSocket = new ServerSocket(0);
        TestServerSocketListener listener = new TestServerSocketListener(serverSocket);

        // pre‑condition: socket is open
        assertFalse("pre‑condition: server socket must be open", serverSocket.isClosed());

        // act
        listener.close();

        // assert
        assertTrue("close() should close the underlying ServerSocket", serverSocket.isClosed());
    }

    @Test
    public void testToStringReturnsLocalAddressWithoutLeadingSlash() throws Exception {
        // arrange
        try (ServerSocket serverSocket = new ServerSocket(0)) {
            TestServerSocketListener listener = new TestServerSocketListener(serverSocket);

            // act
            String result = listener.toString();

            // assert – result must not start with '/' and must contain the bound port number
            assertThat("toString() should not start with '/'", result, not(startsWith("/")));
            assertThat("toString() should contain the local port", result,
                    containsString(String.valueOf(serverSocket.getLocalPort())));
        }
    }

    /* ---------------------------------------------------------------------- */
    /* Edge‑case / private‑method tests                                      */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testSocketAddressToStringStripsLeadingSlash() throws Exception {
        // arrange – address whose toString() returns a string with a slash
        DummySocketAddress address = new DummySocketAddress("/myHost/12345");
        TestServerSocketListener listener = new TestServerSocketListener(new ServerSocket(0));

        // use reflection to access the private method
        Method m = ServerSocketListener.class.getDeclaredMethod("socketAddressToString", SocketAddress.class);
        m.setAccessible(true);

        // act
        String result = (String) m.invoke(listener, address);

        // assert – the part before the last slash is removed
        assertEquals("myHost/12345", result);
    }

    @Test
    public void testSocketAddressToStringReturnsUnchangedWhenNoSlash() throws Exception {
        // arrange – address without any slash
        DummySocketAddress address = new DummySocketAddress("plainAddress");
        TestServerSocketListener listener = new TestServerSocketListener(new ServerSocket(0));

        Method m = ServerSocketListener.class.getDeclaredMethod("socketAddressToString", SocketAddress.class);
        m.setAccessible(true);

        // act
        String result = (String) m.invoke(listener, address);

        // assert
        assertEquals("plainAddress", result);
    }

    @Test(expected = NullPointerException.class)
    public void testSocketAddressToStringThrowsNPEOnNull() throws Exception {
        // arrange
        TestServerSocketListener listener = new TestServerSocketListener(new ServerSocket(0));
        Method m = ServerSocketListener.class.getDeclaredMethod("socketAddressToString", SocketAddress.class);
        m.setAccessible(true);

        // act – passing null should cause a NullPointerException
        m.invoke(listener, (Object) null);
    }
}
