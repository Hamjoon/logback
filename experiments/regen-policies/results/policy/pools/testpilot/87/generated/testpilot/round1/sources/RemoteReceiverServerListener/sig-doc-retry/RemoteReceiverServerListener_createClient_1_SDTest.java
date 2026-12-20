package ch.qos.logback.core.net.server;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Tests the protected {@code createClient(String, Socket)} method of
 * {@link RemoteReceiverServerListener}.
 *
 * The method is exercised via a concrete subclass that simply inherits the
 * implementation from the class under test. The returned {@code RemoteReceiverClient}
 * instance is inspected via reflection to verify that the supplied id and socket
 * are correctly stored.
 */
public class RemoteReceiverServerListener_createClient_1_SDTest {

    /**
     * Minimal concrete subclass that allows us to invoke the protected method.
     * The superclass requires a {@link ServerSocket} in its constructor, so we
     * provide a constructor that forwards a mock {@code ServerSocket} to {@code super}.
     */
    private static class TestListener extends RemoteReceiverServerListener {
        TestListener(ServerSocket serverSocket) {
            super(serverSocket);
        }
        // No additional behaviour is needed for this test.
    }

    @Test
    public void testCreateClient() throws Exception {
        // Arrange
        ServerSocket mockServerSocket = Mockito.mock(ServerSocket.class);
        TestListener listener = new TestListener(mockServerSocket);
        Socket mockSocket = Mockito.mock(Socket.class);
        String expectedId = "client-123";

        // Act
        RemoteReceiverClient client = listener.createClient(expectedId, mockSocket);

        // Assert – the client must be created
        assertNotNull("createClient should return a non‑null client", client);

        // Verify that the id stored inside the client matches the supplied id
        Field idField = client.getClass().getDeclaredField("id");
        idField.setAccessible(true);
        Object actualId = idField.get(client);
        assertEquals("Client id should be the one supplied to createClient", expectedId, actualId);

        // Verify that the socket stored inside the client is the same instance we passed
        Field socketField = client.getClass().getDeclaredField("socket");
        socketField.setAccessible(true);
        Object actualSocket = socketField.get(client);
        assertSame("Client socket should be the same instance supplied to createClient",
                mockSocket, actualSocket);
    }
}
