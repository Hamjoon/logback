package ch.qos.logback.core.net.server;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.Socket;
import java.net.ServerSocket;

/**
 * Tests the {@code RemoteReceiverServerListener#createClient(String, Socket)} method.
 */
public class RemoteReceiverServerListener_createClient_1_SBTest {

    @Test
    public void testCreateClient() throws Exception {
        // Arrange
        String expectedId = "test-client-id";
        Socket mockSocket = Mockito.mock(Socket.class);
        ServerSocket mockServerSocket = Mockito.mock(ServerSocket.class);

        // RemoteReceiverServerListener requires a ServerSocket in its constructor.
        RemoteReceiverServerListener listener = new RemoteReceiverServerListener(mockServerSocket) {
            // No additional behaviour required for the test.
        };

        // Act – invoke the protected method via reflection
        Method createClientMethod = RemoteReceiverServerListener.class
                .getDeclaredMethod("createClient", String.class, Socket.class);
        createClientMethod.setAccessible(true);
        Object clientObj = createClientMethod.invoke(listener, expectedId, mockSocket);

        // Assert – the returned object must be a RemoteReceiverStreamClient
        assertThat("Returned client should be a RemoteReceiverStreamClient",
                clientObj, instanceOf(RemoteReceiverStreamClient.class));

        // Verify that the client holds the supplied id and socket.
        // The fields are declared in the superclass RemoteReceiverClient.
        Class<?> clientClass = clientObj.getClass().getSuperclass(); // RemoteReceiverClient
        Field idField = clientClass.getDeclaredField("clientId");
        idField.setAccessible(true);
        Field socketField = clientClass.getDeclaredField("socket");
        socketField.setAccessible(true);

        String actualId = (String) idField.get(clientObj);
        Socket actualSocket = (Socket) socketField.get(clientObj);

        assertThat("Client id should match the supplied id", actualId, is(expectedId));
        assertThat("Client socket should be the same instance that was supplied", actualSocket, sameInstance(mockSocket));
    }
}
