package ch.qos.logback.core.net.server;

import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.ServerSocket;
import java.net.Socket;

import static org.junit.Assert.*;

public class RemoteReceiverServerListener_createClient_1_SBDTest {

    /**
     * Verify that {@code RemoteReceiverServerListener#createClient(String, Socket)}
     * creates a {@link RemoteReceiverStreamClient} with the supplied id and socket.
     */
    @Test
    public void testCreateClient() throws Exception {
        // Arrange – a mocked socket and a dummy ServerSocket required by the listener's ctor
        Socket mockSocket = Mockito.mock(Socket.class);
        ServerSocket dummyServerSocket = Mockito.mock(ServerSocket.class);
        final String expectedId = "test-client";

        // Subclass the abstract listener only to expose the protected createClient method.
        RemoteReceiverServerListener listener = new RemoteReceiverServerListener(dummyServerSocket) {
            public RemoteReceiverClient createClientPublic(String id, Socket socket) throws IOException {
                return super.createClient(id, socket);
            }
        };

        // Act – invoke the method under test
        RemoteReceiverClient client = listener.createClientPublic(expectedId, mockSocket);

        // Assert – the returned client is a RemoteReceiverStreamClient
        assertTrue("client should be an instance of RemoteReceiverStreamClient",
                client instanceof RemoteReceiverStreamClient);
        RemoteReceiverStreamClient streamClient = (RemoteReceiverStreamClient) client;

        // Verify the client id (accessed via reflection, as the getter may be package‑private)
        Field clientIdField = RemoteReceiverStreamClient.class.getDeclaredField("clientId");
        clientIdField.setAccessible(true);
        Object actualId = clientIdField.get(streamClient);
        assertEquals("client id should match the supplied id", expectedId, actualId);

        // Verify that the socket stored inside the client is the same mock we passed
        Field socketField = RemoteReceiverStreamClient.class.getDeclaredField("socket");
        socketField.setAccessible(true);
        Object actualSocket = socketField.get(streamClient);
        assertSame("socket instance should be the one supplied to createClient",
                mockSocket, actualSocket);
    }
}
