package ch.qos.logback.core.net.server;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import java.io.IOException;
import java.io.Serializable;
import java.lang.reflect.Method;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class RemoteReceiverServerListenerTest {

    private ServerSocket serverSocket;
    private RemoteReceiverServerListener listener;

    @Before
    public void setUp() throws IOException {
        // bind to an arbitrary free port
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
     * Helper that opens a client socket to the server socket in a separate thread.
     * The socket is kept open until the test finishes (it will be closed by the
     * test's tearDown).
     */
    private Thread startClientConnector() {
        Thread t = new Thread(() -> {
            try (Socket ignored = new Socket("localhost", serverSocket.getLocalPort())) {
                // keep the socket open for a short while so acceptClient can grab it
                Thread.sleep(200);
            } catch (Exception e) {
                // ignore – the test will fail if acceptClient cannot obtain a connection
            }
        });
        t.start();
        return t;
    }

    @Test
    public void testAcceptClientCreatesRemoteReceiverClient() throws Exception {
        Thread clientThread = startClientConnector();

        // acceptClient should return a RemoteReceiverClient that wraps the accepted socket
        RemoteReceiverClient client = listener.acceptClient();

        assertNotNull("acceptClient should not return null", client);
        assertThat("Returned client should implement RemoteReceiverClient", client,
                instanceOf(RemoteReceiverClient.class));

        // The concrete class is expected to be RemoteReceiverStreamClient
        assertThat("Returned client should be a RemoteReceiverStreamClient",
                client.getClass().getSimpleName(), equalTo("RemoteReceiverStreamClient"));

        // Verify that the client can be used as a ContextAware (no exception)
        client.addInfo("test info");

        // clean up
        client.close();
        clientThread.join(500);
    }

    @Test
    public void testCreateClientViaReflection() throws Exception {
        // Prepare a socket pair: a temporary server socket that we accept a connection from
        try (ServerSocket tempServer = new ServerSocket(0);
             Socket clientSide = new Socket("localhost", tempServer.getLocalPort())) {

            Socket serverSide = tempServer.accept();

            // Use reflection to call the protected createClient method
            Method createClientMethod = RemoteReceiverServerListener.class
                    .getDeclaredMethod("createClient", String.class, Socket.class);
            createClientMethod.setAccessible(true);

            Object result = createClientMethod.invoke(listener, "client-123", serverSide);

            assertNotNull("createClient should not return null", result);
            assertThat("Result should be a RemoteReceiverClient",
                    result, instanceOf(RemoteReceiverClient.class));

            RemoteReceiverClient createdClient = (RemoteReceiverClient) result;
            // Verify that the client can receive events via its queue
            BlockingQueue<Serializable> queue = new LinkedBlockingQueue<>();
            createdClient.setQueue(queue);
            String testEvent = "event";
            assertTrue("offer should succeed", createdClient.offer(testEvent));
            assertEquals("Queue should contain the offered event", testEvent, queue.take());

            // close the client
            createdClient.close();
        }
    }

    @Test
    public void testCloseClosesUnderlyingServerSocket() throws IOException, InterruptedException {
        assertFalse("Server socket should be open before close()", serverSocket.isClosed());

        listener.close();

        assertTrue("Server socket must be closed after listener.close()", serverSocket.isClosed());

        // After closing, acceptClient should throw an IOException
        try {
            listener.acceptClient();
            fail("acceptClient should throw IOException after listener is closed");
        } catch (IOException expected) {
            // expected path
        }
    }

    @Test
    public void testToStringContainsClassNameAndPort() {
        String s = listener.toString();
        assertNotNull("toString must not return null", s);
        assertThat("toString should contain class name", s, containsString(RemoteReceiverServerListener.class.getSimpleName()));
        assertThat("toString should contain the server socket's local port",
                s, containsString(String.valueOf(serverSocket.getLocalPort())));
    }
}
