package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.RemoteReceiverClient;
import ch.qos.logback.core.net.server.RemoteReceiverStreamClient;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.Socket;

import static org.junit.Assert.*;

public class RemoteReceiverServerListener_createClient_1_SBDTest {

    /**
     * Verify that {@code RemoteReceiverServerListener#createClient(String, Socket)}
     * creates a {@link RemoteReceiverStreamClient} with the supplied id and socket.
     */
    @Test
    public void testCreateClient() throws Exception {
        // Arrange – a mocked socket and a concrete listener exposing the protected method
        Socket mockSocket = Mockito.mock(Socket.class);
        final String expectedId = "test-client";

        RemoteReceiverServerListener listener = new RemoteReceiverServerListener() {
            // abstract callbacks – not needed for this test
            @Override
            protected void onStart() { /* no‑op */ }

            @Override
            protected void onStop() { /* no‑op */ }

            // expose the protected createClient for testing
            public RemoteReceiverClient createClientPublic(String id, Socket socket) throws IOException {
                return super.createClient(id, socket);
            }
        };

        // Act – invoke the method under test
        RemoteReceiverClient client = ((RemoteReceiverServerListener) listener)
                .createClientPublic(expectedId, mockSocket);

        // Assert – the returned client is a RemoteReceiverStreamClient with correct state
        assertTrue("client should be an instance of RemoteReceiverStreamClient",
                client instanceof RemoteReceiverStreamClient);

        RemoteReceiverStreamClient streamClient = (RemoteReceiverStreamClient) client;

        // Verify the client id (the class provides a getter for it)
        assertEquals("client id should match the supplied id", expectedId, streamClient.getClientId());

        // Verify that the socket stored inside the client is the same mock we passed
        Field socketField = RemoteReceiverStreamClient.class.getDeclaredField("socket");
        socketField.setAccessible(true);
        Object actualSocket = socketField.get(streamClient);
        assertSame("socket instance should be the one supplied to createClient", mockSocket, actualSocket);
    }
}
