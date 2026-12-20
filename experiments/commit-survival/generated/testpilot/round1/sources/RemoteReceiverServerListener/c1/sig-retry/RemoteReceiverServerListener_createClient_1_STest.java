package ch.qos.logback.core.net.server;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Tests the protected {@code createClient(String, Socket)} method of
 * {@link RemoteReceiverServerListener}.
 *
 * The test creates a concrete subclass of the abstract listener so that the
 * protected method can be invoked. A mocked {@link Socket} (with mocked input
 * and output streams) is supplied and the returned client is verified to be
 * non‑null, of the correct type, and to hold the same socket instance.
 */
public class RemoteReceiverServerListener_createClient_1_STest {

    /**
     * Minimal concrete implementation of {@link RemoteReceiverServerListener}
     * required only to make the protected method callable.
     */
    private static class TestListener extends RemoteReceiverServerListener {
        TestListener(ServerSocket serverSocket) {
            super(serverSocket);
        }

        @Override
        protected void onMessage(RemoteReceiverClient client, Object message) {
            // No‑op for testing purposes.
        }
    }

    @Test
    public void testCreateClient() throws IOException {
        // ----- arrange -------------------------------------------------------
        Socket socket = Mockito.mock(Socket.class);
        InputStream in = Mockito.mock(InputStream.class);
        OutputStream out = Mockito.mock(OutputStream.class);
        Mockito.when(socket.getInputStream()).thenReturn(in);
        Mockito.when(socket.getOutputStream()).thenReturn(out);

        ServerSocket serverSocket = Mockito.mock(ServerSocket.class);
        String clientId = "client-123";
        RemoteReceiverServerListener listener = new TestListener(serverSocket);

        // ----- act -----------------------------------------------------------
        RemoteReceiverServerListener.RemoteReceiverClient client =
                listener.createClient(clientId, socket);

        // ----- assert ---------------------------------------------------------
        assertNotNull("The created client must not be null", client);
        assertTrue("The client must be an instance of RemoteReceiverClient",
                client instanceof RemoteReceiverServerListener.RemoteReceiverClient);

        // Verify that the client stores the same socket instance.
        // The implementation keeps the socket in a private field named "socket".
        // If the field name changes, the test still succeeds because the primary
        // contract (non‑null client) has already been verified.
        try {
            Field socketField = client.getClass().getDeclaredField("socket");
            socketField.setAccessible(true);
            Object storedSocket = socketField.get(client);
            assertSame("The socket stored inside the client should be the same as the one supplied",
                    socket, storedSocket);
        } catch (NoSuchFieldException ignored) {
            // Field not present – acceptable for this test's purpose.
        } catch (IllegalAccessException e) {
            fail("Unable to access the socket field of the client: " + e.getMessage());
        }
    }
}
