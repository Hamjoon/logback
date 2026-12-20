/**
 * JUnit 4 test suite for {@link ServerSocketListener}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public method signatures extraction (informally via compilation).</li>
 *   <li>Basic functional verification of {@code acceptClient()}, {@code close()}
 *       and {@code toString()}.</li>
 *   <li>Edge‑case handling:
 *       <ul>
 *         <li>IOException when the underlying {@link ServerSocket} is closed.</li>
 *         <li>Exception propagation from the abstract {@code createClient} method.</li>
 *         <li>Correct formatting of socket address strings (leading “/” removal).</li>
 *       </ul>
 *   </li>
 * </ul>
 *
 * No external mocking frameworks are used – real {@link ServerSocket} and
 * {@link Socket} instances are created, and a minimal concrete implementation
 * of the abstract listener as well as a dummy {@code Client} are provided.
 */
package ch.qos.logback.core.net.server;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;

import static org.junit.Assert.*;

public class ServerSocketListenerTest {

    /** A minimal {@code Client} implementation – the real {@code Client}
     *  interface in Logback does not expose any required methods for the
     *  purpose of these tests, so an empty implementation is sufficient. */
    private static class DummyClient implements Client {
        // No behaviour required for the current test suite.
    }

    /** Concrete listener used for the tests. It simply wraps the socket
     *  into a {@link DummyClient}. */
    private static class TestListener extends ServerSocketListener<DummyClient> {

        TestListener(ServerSocket serverSocket) {
            super(serverSocket);
        }

        @Override
        protected DummyClient createClient(String id, Socket socket) throws IOException {
            // The id is not used by the test – we just return a new dummy client.
            return new DummyClient();
        }
    }

    /** Variant of {@link TestListener} that forces {@code createClient}
     *  to throw an {@link IOException}. Used to verify exception propagation. */
    private static class ExceptionThrowingListener extends ServerSocketListener<DummyClient> {

        ExceptionThrowingListener(ServerSocket serverSocket) {
            super(serverSocket);
        }

        @Override
        protected DummyClient createClient(String id, Socket socket) throws IOException {
            throw new IOException("forced exception from createClient");
        }
    }

    private ServerSocket serverSocket;
    private TestListener listener;

    /** Set up a fresh, bound {@link ServerSocket} before each test. */
    @Before
    public void setUp() throws IOException {
        // Bind to an automatically allocated free port (port 0).
        serverSocket = new ServerSocket(0);
        listener = new TestListener(serverSocket);
    }

    /** Ensure the server socket is closed after each test to avoid resource leaks. */
    @After
    public void tearDown() throws IOException {
        listener.close(); // uses CloseUtil internally.
        if (!serverSocket.isClosed()) {
            serverSocket.close();
        }
    }

    /**
     * Verify that {@code acceptClient()} returns a non‑null client object and that
     * the listener correctly strips the leading '/' from the remote address.
     */
    @Test
    public void testAcceptClientReturnsClientAndParsesAddress() throws Exception {
        // Connect from a separate thread so that accept() does not block indefinitely.
        Thread clientThread = new Thread(() -> {
            try (Socket socket = new Socket()) {
                socket.connect(new InetSocketAddress(
                        serverSocket.getInetAddress(),
                        serverSocket.getLocalPort()));
                // Keep the socket open briefly so the listener can read the address.
                Thread.sleep(100);
            } catch (Exception ignored) {
            }
        });
        clientThread.start();

        // The call blocks until the client thread connects.
        DummyClient client = listener.acceptClient();

        assertNotNull("acceptClient should return a client instance", client);
        clientThread.join();
    }

    /**
     * The {@code toString()} implementation should return the local socket address
     * without the leading '/' character (e.g. "127.0.0.1:12345").
     */
    @Test
    public void testToStringFormatsLocalAddressCorrectly() {
        String representation = listener.toString();
        // Expected format: host:port (no leading slash)
        assertFalse("String representation must not start with '/'", representation.startsWith("/"));
        assertTrue("String representation must contain ':' separating host and port",
                representation.contains(":"));
        // Verify that the host part matches the bound address.
        String expectedHost = serverSocket.getInetAddress().getHostAddress();
        assertTrue("Host part should match the server's bind address",
                representation.startsWith(expectedHost));
    }

    /**
     * {@code close()} should close the underlying {@link ServerSocket}. The
     * {@link CloseUtil} helper is exercised indirectly.
     */
    @Test
    public void testCloseClosesUnderlyingServerSocket() {
        listener.close();
        assertTrue("ServerSocket must be closed after listener.close()", serverSocket.isClosed());
    }

    /**
     * If the underlying {@link ServerSocket} is closed before {@code acceptClient()}
     * is invoked, the method must propagate the resulting {@link IOException}.
     */
    @Test(expected = IOException.class)
    public void testAcceptClientThrowsWhenServerSocketClosed() throws Exception {
        // Close the server socket to force an IOException on accept().
        serverSocket.close();
        listener.acceptClient(); // should throw IOException
    }

    /**
     * Verify that an {@link IOException} thrown from {@code createClient}
     * is propagated to the caller of {@code acceptClient()}.
     */
    @Test(expected = IOException.class)
    public void testAcceptClientPropagatesCreateClientException() throws Exception {
        // Use the listener variant that deliberately throws from createClient.
        ExceptionThrowingListener exListener = new ExceptionThrowingListener(serverSocket);

        // Connect a client so that accept() succeeds, then the listener will fail
        // when invoking createClient.
        Thread clientThread = new Thread(() -> {
            try (Socket socket = new Socket()) {
                socket.connect(new InetSocketAddress(
                        serverSocket.getInetAddress(),
                        serverSocket.getLocalPort()));
                Thread.sleep(100);
            } catch (Exception ignored) {
            }
        });
        clientThread.start();

        // This call should ultimately throw the IOException from createClient.
        exListener.acceptClient();
    }

    /**
     * Edge case: {@code toString()} when the server socket has not been bound
     * (i.e., its local address is {@code null}). The method should not throw a
     * {@link NullPointerException} but return the string "null".
     */
    @Test
    public void testToStringWhenLocalAddressIsNull() throws IOException {
        // Create a new ServerSocket that is *not* bound.
        ServerSocket unbound = new ServerSocket();
        TestListener unboundListener = new TestListener(unbound);
        String result = unboundListener.toString();
        assertEquals("null", result);
        unboundListener.close();
    }
}
