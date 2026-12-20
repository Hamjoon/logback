package ch.qos.logback.core.net.server;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Tests the protected {@code createClient(String,Socket)} method of
 * {@link RemoteReceiverServerListener}.
 *
 * The method is exercised via a concrete subclass of the listener that exposes
 * the protected method as {@code public}. A mocked {@link Socket} supplies
 * deterministic input and output streams so that no real network activity is
 * performed.
 */
public class RemoteReceiverServerListener_createClient_1_SDTest {

    /**
     * Simple concrete subclass that makes {@code createClient} publicly
     * accessible for the test.
     */
    private static class TestListener extends RemoteReceiverServerListener {
        TestListener(ServerSocket serverSocket) {
            super(serverSocket);
        }

        /** Exposes the protected method for the test. */
        public Thread createClientPublic(String clientId, Socket socket) {
            return super.createClient(clientId, socket);
        }
    }

    @Test
    public void testCreateClient() throws Exception {
        // ------------------------------------------------------------
        // Arrange – a mock socket that returns simple in/out streams
        // ------------------------------------------------------------
        Socket mockSocket = Mockito.mock(Socket.class);
        ByteArrayInputStream dummyIn = new ByteArrayInputStream(new byte[0]);
        ByteArrayOutputStream dummyOut = new ByteArrayOutputStream();

        Mockito.when(mockSocket.getInputStream()).thenReturn(dummyIn);
        Mockito.when(mockSocket.getOutputStream()).thenReturn(dummyOut);

        // mock ServerSocket – the listener never uses it in this test
        ServerSocket mockServerSocket = Mockito.mock(ServerSocket.class);

        // ------------------------------------------------------------
        // Act – invoke the protected method via the concrete subclass
        // ------------------------------------------------------------
        TestListener listener = new TestListener(mockServerSocket);
        Thread client = listener.createClientPublic("testClient", mockSocket);

        // ------------------------------------------------------------
        // Assert – basic contract checks
        // ------------------------------------------------------------
        assertNotNull("createClient must not return null", client);
        // The client is a Thread; its name is set to contain the supplied id.
        assertThat("Thread name should contain the client id",
                client.getName(), Matchers.containsString("testClient"));
        // Verify that the listener indeed asked the socket for its streams.
        Mockito.verify(mockSocket).getInputStream();
        Mockito.verify(mockSocket).getOutputStream();

        // ------------------------------------------------------------
        // Clean‑up – stop the client thread to avoid stray background threads
        // ------------------------------------------------------------
        client.interrupt();   // safe termination for the test
    }
}
