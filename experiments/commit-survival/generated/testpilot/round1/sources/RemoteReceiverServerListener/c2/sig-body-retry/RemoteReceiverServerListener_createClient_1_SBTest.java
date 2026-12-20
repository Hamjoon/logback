package ch.qos.logback.core.net.server;

import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.ServerSocket;
import java.net.Socket;

import static org.junit.Assert.*;

public class RemoteReceiverServerListener_createClient_1_SBTest {

    @Test
    public void testCreateClient() throws Exception {
        // Arrange: mock a ServerSocket (required by the constructor) and a client Socket
        ServerSocket mockServerSocket = Mockito.mock(ServerSocket.class);
        Socket mockSocket = Mockito.mock(Socket.class);

        // Create the listener using the mocked ServerSocket
        RemoteReceiverServerListener listener = new RemoteReceiverServerListener(mockServerSocket);

        // Act: invoke the protected createClient method (accessible because we are in the same package)
        RemoteReceiverClient client = listener.createClient("testId", mockSocket);

        // Assert: the returned client is not null and of the expected concrete type
        assertNotNull("client should not be null", client);
        assertTrue("client should be an instance of RemoteReceiverStreamClient",
                client instanceof RemoteReceiverStreamClient);

        // Verify that the id field was set correctly
        Field idField = client.getClass().getDeclaredField("id");
        idField.setAccessible(true);
        Object idValue = idField.get(client);
        assertEquals("client id should match the supplied id", "testId", idValue);

        // Verify that the socket field was set correctly
        Field socketField = client.getClass().getDeclaredField("socket");
        socketField.setAccessible(true);
        Object socketValue = socketField.get(client);
        assertSame("client socket should be the supplied socket", mockSocket, socketValue);
    }
}
