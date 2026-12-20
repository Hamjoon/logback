package ch.qos.logback.core.net.server;

import org.junit.Test;
import org.junit.After;
import org.junit.Before;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class RemoteReceiverServerListenerTest {

    private ServerSocket serverSocket;
    private RemoteReceiverServerListener listener;

    @Before
    public void setUp() throws IOException {
        // bind to an automatically allocated free port
        serverSocket = new ServerSocket(0);
        listener = new RemoteReceiverServerListener(serverSocket);
    }

    @After
    public void tearDown() throws IOException {
        if (listener != null) {
            listener.close();
        }
        if (serverSocket != null && !serverSocket.isClosed()) {
            serverSocket.close();
        }
    }

    /**
     * Verify that the protected {@code createClient} method creates an instance of
     * {@code RemoteReceiverStreamClient} and that the supplied id and socket are
     * passed to the constructor (indirectly verified by the class type).
     */
    @Test
    public void testCreateClientReturnsRemoteReceiverStreamClient() throws IOException,
            NoSuchMethodException, IllegalAccessException, InvocationTargetException, ClassNotFoundException {

        // arrange – obtain a real Socket from a temporary connection
        ServerSocket tmpServer = new ServerSocket(0);
        int port = tmpServer.getLocalPort();

        // client side connects to the temporary server
        Socket clientSide = new Socket("localhost", port);
        // server side accepts the connection
        Socket serverSide = tmpServer.accept();

        // act – invoke the protected method via reflection
        Method createClientMethod = RemoteReceiverServerListener.class
                .getDeclaredMethod("createClient", String.class, Socket.class);
        createClientMethod.setAccessible(true);
        Object clientObj = createClientMethod.invoke(listener, "testId", serverSide);

        // assert – the returned object must be a RemoteReceiverStreamClient
        Class<?> expectedClass = Class.forName(
                "ch.qos.logback.core.net.server.RemoteReceiverStreamClient");
        assertTrue("createClient should return a RemoteReceiverStreamClient",
                expectedClass.isInstance(clientObj));

        // clean‑up temporary sockets
        clientSide.close();
        tmpServer.close();
    }

    /**
     * Verify that {@code acceptClient()} blocks until a remote socket connects,
     * then returns a non‑null {@code RemoteReceiverClient} instance.
     */
    @Test(timeout = 3000)
    public void testAcceptClientCreatesRemoteReceiverClient() throws Exception {
        final int port = serverSocket.getLocalPort();

        // Prepare a latch so the client thread can signal when it has connected
        final CountDownLatch connectLatch = new CountDownLatch(1);

        // Start a thread that connects to the ServerSocket
        Thread connector = new Thread(() -> {
            try (Socket socket = new Socket("localhost", port)) {
                // Signal that the connection has been established
                connectLatch.countDown();
                // Keep the socket open long enough for acceptClient() to return
                Thread.sleep(500);
            } catch (Exception ignored) {
            }
        });
        connector.start();

        // Ensure the client thread has attempted the connection
        assertTrue("Connector thread did not start in time",
                connectLatch.await(1, TimeUnit.SECONDS));

        // Call acceptClient – it should return a RemoteReceiverClient
        RemoteReceiverClient client = listener.acceptClient();

        assertNotNull("acceptClient should return a non‑null client", client);
        assertTrue("Returned client should implement RemoteReceiverClient",
                client instanceof RemoteReceiverClient);
    }

    /**
     * Verify that {@code close()} actually closes the underlying ServerSocket.
     */
    @Test
    public void testCloseClosesUnderlyingServerSocket() throws IOException {
        assertFalse("ServerSocket should be open before close()", serverSocket.isClosed());

        listener.close();

        assertTrue("ServerSocket should be closed after listener.close()", serverSocket.isClosed());
    }

    /**
     * Verify that {@code toString()} contains the class name and the local port,
     * which helps debugging.
     */
    @Test
    public void testToStringContainsClassNameAndPort() {
        String description = listener.toString();

        assertNotNull("toString() must not return null", description);
        assertThat("toString() should contain the class name",
                description, Matchers.containsString(RemoteReceiverServerListener.class.getSimpleName()));
        assertThat("toString() should contain the listening port",
                description, Matchers.containsString(Integer.toString(serverSocket.getLocalPort())));
    }
}
