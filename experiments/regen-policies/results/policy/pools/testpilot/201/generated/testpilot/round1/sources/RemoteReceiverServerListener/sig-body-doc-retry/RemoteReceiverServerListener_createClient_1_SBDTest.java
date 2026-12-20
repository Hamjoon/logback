package ch.qos.logback.core.net.server;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.ServerSocket;
import java.net.Socket;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests the {@link RemoteReceiverServerListener#createClient(String, Socket)} method.
 */
public class RemoteReceiverServerListener_createClient_1_SBDTest {

    /**
     * Helper subclass that exposes the protected {@code createClient} method.
     */
    private static class TestListener extends RemoteReceiverServerListener {
        TestListener(ServerSocket serverSocket) {
            super(serverSocket);
        }

        RemoteReceiverClient invokeCreateClient(String id, Socket socket) throws IOException {
            return super.createClient(id, socket);
        }
    }

    @Test
    public void testCreateClient() throws Exception {
        // Arrange
        String expectedId = "client-123";
        Socket mockSocket = Mockito.mock(Socket.class);
        ServerSocket mockServerSocket = Mockito.mock(ServerSocket.class);
        TestListener listener = new TestListener(mockServerSocket);

        // Act
        RemoteReceiverClient client = listener.invokeCreateClient(expectedId, mockSocket);

        // Assert: correct concrete type
        assertThat(client, instanceOf(RemoteReceiverStreamClient.class));

        // Use reflection to verify the internal state (id and socket fields)
        Field idField = RemoteReceiverStreamClient.class.getDeclaredField("id");
        idField.setAccessible(true);
        Object actualId = idField.get(client);
        assertEquals("The client id should match the supplied id", expectedId, actualId);

        Field socketField = RemoteReceiverStreamClient.class.getDeclaredField("socket");
        socketField.setAccessible(true);
        Object actualSocket = socketField.get(client);
        assertSame("The client socket should be the same instance that was passed in", mockSocket, actualSocket);
    }
}
