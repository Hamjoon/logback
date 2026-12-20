package ch.qos.logback.core.net.server;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Tests for {@link RemoteReceiverServerListener#createClient(String, Socket)}.
 */
public class RemoteReceiverServerListener_createClient_1_SBDTest {

    /**
     * A concrete subclass that exposes the protected {@code createClient} method.
     * It forwards the required {@code ServerSocket} argument to the superclass
     * constructor.
     */
    private static class TestListener extends RemoteReceiverServerListener {

        TestListener(ServerSocket serverSocket) {
            super(serverSocket);
        }

        @Override
        protected RemoteReceiverClient createClient(String id, Socket socket) throws IOException {
            // delegate to the super implementation (the method under test)
            return super.createClient(id, socket);
        }
    }

    @Test
    public void testCreateClient() throws Exception {
        // Arrange
        String expectedId = "test-client-id";
        Socket mockSocket = Mockito.mock(Socket.class);
        ServerSocket mockServerSocket = Mockito.mock(ServerSocket.class);
        TestListener listener = new TestListener(mockServerSocket);

        // Act
        RemoteReceiverClient client = listener.createClient(expectedId, mockSocket);

        // Assert – basic contract
        assertNotNull("createClient should not return null", client);
        assertThat("client should be an instance of RemoteReceiverStreamClient",
                client, instanceOf(RemoteReceiverStreamClient.class));

        // Assert – internal state (id and socket) using reflection
        // RemoteReceiverClient (superclass) holds the id; the field name in Logback is "clientId"
        Field idField = null;
        Class<?> clazz = client.getClass();
        while (clazz != null && idField == null) {
            try {
                idField = clazz.getDeclaredField("clientId");
            } catch (NoSuchFieldException e) {
                // try alternative name used in older versions
                try {
                    idField = clazz.getDeclaredField("id");
                } catch (NoSuchFieldException ignored) {
                    // continue searching in superclass
                }
            }
            clazz = clazz.getSuperclass();
        }
        assertNotNull("Unable to locate client id field via reflection", idField);
        idField.setAccessible(true);
        Object actualId = idField.get(client);
        assertEquals("Client id should match the supplied id", expectedId, actualId);

        // Socket field – name is typically "socket"
        Field socketField = null;
        clazz = client.getClass();
        while (clazz != null && socketField == null) {
            try {
                socketField = clazz.getDeclaredField("socket");
            } catch (NoSuchFieldException e) {
                clazz = clazz.getSuperclass();
            }
        }
        assertNotNull("Unable to locate socket field via reflection", socketField);
        socketField.setAccessible(true);
        Object actualSocket = socketField.get(client);
        assertSame("Client socket should be the same instance supplied to createClient",
                mockSocket, actualSocket);
    }
}
