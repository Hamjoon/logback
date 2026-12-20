package ch.qos.logback.core.net.server;

import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.ServerSocket;
import java.net.Socket;

import static org.junit.Assert.*;

public class RemoteReceiverServerListener_createClient_1_SBTest {

    /**
     * Minimal concrete subclass of {@link RemoteReceiverServerListener}. The only
     * requirement is to provide a constructor that forwards a {@link ServerSocket}
     * to the superclass. No lifecycle callbacks need to be overridden for this
     * test because they are not used when exercising {@code createClient(...)}.
     */
    private static class TestListener extends RemoteReceiverServerListener {
        TestListener(ServerSocket serverSocket) {
            super(serverSocket);
        }
    }

    @Test
    public void testCreateClient() throws Exception {
        // Arrange
        Socket mockSocket = Mockito.mock(Socket.class);
        ServerSocket mockServerSocket = Mockito.mock(ServerSocket.class);
        String expectedId = "client-42";

        RemoteReceiverServerListener listener = new TestListener(mockServerSocket);

        // Act
        RemoteReceiverClient client = listener.createClient(expectedId, mockSocket);

        // Assert – correct concrete type
        assertTrue("Returned client should be a RemoteReceiverStreamClient",
                client instanceof RemoteReceiverStreamClient);

        // Assert – internal state (id and socket) via reflection
        Class<?> clientClass = client.getClass();

        Field idField = clientClass.getDeclaredField("id");
        idField.setAccessible(true);
        Object actualId = idField.get(client);
        assertEquals("Client id should match the supplied id", expectedId, actualId);

        Field socketField = clientClass.getDeclaredField("socket");
        socketField.setAccessible(true);
        Object actualSocket = socketField.get(client);
        assertSame("Client socket should be the same instance that was supplied",
                mockSocket, actualSocket);
    }
}
