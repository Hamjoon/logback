package ch.qos.logback.core.net.server;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import org.junit.Test;

/**
 * Unit tests for {@link RemoteReceiverServerListener}.
 *
 * The tests verify:
 * <ul>
 *   <li>that {@code createClient(..)} creates an instance of the expected concrete class</li>
 *   <li>that {@code acceptClient()} returns a {@link RemoteReceiverClient} when a socket connects</li>
 *   <li>that {@code close()} really closes the underlying {@link ServerSocket}</li>
 *   <li>that {@code toString()} returns a non‑null, informative representation</li>
 *   <li>that calling {@code acceptClient()} after the listener has been closed results in an {@link IOException}</li>
 * </ul>
 *
 * No external mocking frameworks are used for library classes – real {@link ServerSocket}
 * and {@link Socket} instances are created.  The protected {@code createClient} method is
 * exercised via reflection because it is not part of the public API.
 */
public class RemoteReceiverServerListenerTest {

    /**
     * Helper that creates a {@link RemoteReceiverServerListener} backed by a
     * fresh {@link ServerSocket} bound to an automatically allocated port.
     */
    private RemoteReceiverServerListener newListener(ServerSocket serverSocket) {
        return new RemoteReceiverServerListener(serverSocket);
    }

    @Test
    public void testCreateClientViaReflection_returnsRemoteReceiverStreamClient() throws Exception {
        // Arrange: a dummy socket (does not need to be connected)
        try (ServerSocket dummyServer = new ServerSocket(0);
             Socket dummySocket = new Socket()) {

            RemoteReceiverServerListener listener = newListener(dummyServer);

            // Use reflection to access the protected method
            Method createClientMethod = ServerSocketListener.class
                    .getDeclaredMethod("createClient", String.class, Socket.class);
            createClientMethod.setAccessible(true);

            // Act
            Object client = createClientMethod.invoke(listener, "clientId", dummySocket);

            // Assert: the returned object implements RemoteReceiverClient
            assertTrue("Returned object should implement RemoteReceiverClient",
                    client instanceof RemoteReceiverClient);

            // Assert: the concrete class name should be RemoteReceiverStreamClient
            String expectedClassName = "ch.qos.logback.core.net.server.RemoteReceiverStreamClient";
            assertEquals("Concrete client class should be RemoteReceiverStreamClient",
                    expectedClassName, client.getClass().getName());
        }
    }

    @Test
    public void testAcceptClientCreatesRemoteReceiverClient() throws Exception {
        // Arrange: start a real ServerSocket on a free port
        try (ServerSocket serverSocket = new ServerSocket(0)) {
            RemoteReceiverServerListener listener = newListener(serverSocket);

            // Latch to make sure the client connects before we call acceptClient
            CountDownLatch connectionLatch = new CountDownLatch(1);

            Thread clientThread = new Thread(() -> {
                try (Socket socket = new Socket("localhost", serverSocket.getLocalPort())) {
                    // Signal that the socket has been created and connected
                    connectionLatch.countDown();
                    // Keep the socket open long enough for the listener to accept it
                    Thread.sleep(200);
                } catch (Exception e) {
                    // Ignored for test purposes
                }
            });
            clientThread.start();

            // Wait until the client socket is ready (or timeout)
            assertTrue("Client failed to connect within timeout",
                    connectionLatch.await(2, TimeUnit.SECONDS));

            // Act: accept the incoming connection
            RemoteReceiverClient client = listener.acceptClient();

            // Assert
            assertNotNull("acceptClient should return a non‑null client", client);
            assertTrue("Returned client should be an instance of RemoteReceiverClient",
                    client instanceof RemoteReceiverClient);
            assertEquals("Concrete client class should be RemoteReceiverStreamClient",
                    "ch.qos.logback.core.net.server.RemoteReceiverStreamClient",
                    client.getClass().getName());

            // Cleanup
            client.close();
            listener.close();
            clientThread.join();
        }
    }

    @Test
    public void testCloseClosesUnderlyingServerSocket() throws IOException {
        // Arrange
        ServerSocket serverSocket = new ServerSocket(0);
        RemoteReceiverServerListener listener = newListener(serverSocket);
        assertFalse("ServerSocket should be open before close()", serverSocket.isClosed());

        // Act
        listener.close();

        // Assert
        assertTrue("ServerSocket must be closed after listener.close()", serverSocket.isClosed());
    }

    @Test
    public void testAcceptClientAfterCloseThrowsIOException() throws Exception {
        // Arrange
        ServerSocket serverSocket = new ServerSocket(0);
        RemoteReceiverServerListener listener = newListener(serverSocket);
        listener.close(); // close immediately

        // Act & Assert
        try {
            listener.acceptClient();
            fail("Expected IOException when calling acceptClient() on a closed listener");
        } catch (IOException expected) {
            // Expected path
            assertThat(expected.getMessage(), anyOf(
                    containsString("Socket closed"),
                    containsString("closed")));
        } finally {
            serverSocket.close();
        }
    }

    @Test
    public void testToStringReturnsNonEmptyDescription() throws IOException {
        // Arrange
        ServerSocket serverSocket = new ServerSocket(0);
        RemoteReceiverServerListener listener = newListener(serverSocket);

        // Act
        String description = listener.toString();

        // Assert
        assertNotNull("toString() must not return null", description);
        assertThat("toString() should contain class name", description,
                containsString(RemoteReceiverServerListener.class.getSimpleName()));
        assertThat("toString() should contain the server socket's local port",
                description, containsString(String.valueOf(serverSocket.getLocalPort())));

        // Cleanup
        listener.close();
        serverSocket.close();
    }
}
