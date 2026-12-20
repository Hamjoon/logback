package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.RemoteReceiverClient;
import ch.qos.logback.core.net.server.RemoteReceiverStreamClient;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.Socket;

import static org.junit.Assert.*;

public class RemoteReceiverServerListener_createClient_1_SBTest {

    /**
     * A thin concrete subclass that simply exposes the protected {@code createClient}
     * method so that it can be invoked from the test.
     */
    private static class TestListener extends RemoteReceiverServerListener {
        @Override
        protected RemoteReceiverClient createClient(String id, Socket socket) throws IOException {
            // delegate to the real implementation
            return super.createClient(id, socket);
        }

        // The original class expects a ServerSocket in its constructor in some Logback versions.
        // Providing a no‑arg constructor works for the current source we are testing.
        public TestListener() {
            super();
        }
    }

    @Test
    public void testCreateClient() throws Exception {
        // Arrange
        TestListener listener = new TestListener();
        Socket mockSocket = Mockito.mock(Socket.class);
        String expectedId = "client-123";

        // Act
        RemoteReceiverClient client = listener.createClient(expectedId, mockSocket);

        // Assert – correct concrete type
        assertTrue("Returned client should be a RemoteReceiverStreamClient",
                client instanceof RemoteReceiverStreamClient);

        // Assert – client id is correctly propagated
        assertEquals("Client id should be the one passed to createClient",
                expectedId, client.getClientId());

        // Assert – the socket reference stored inside the client is the same mock
        Field socketField = RemoteReceiverClient.class.getDeclaredField("socket");
        socketField.setAccessible(true);
        Object storedSocket = socketField.get(client);
        assertSame("The socket stored in the client must be the same instance supplied",
                mockSocket, storedSocket);
    }
}
