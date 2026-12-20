package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.RemoteReceiverServerListener;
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
     * Minimal concrete subclass of {@link RemoteReceiverServerListener} that supplies the
     * abstract lifecycle callbacks required by {@link RemoteReceiverServerListener}'s
     * super‑class {@code ServerListenerBase}.  The callbacks are no‑ops because the
     * test only exercises {@code createClient(String,Socket)}.
     */
    private static class TestListener extends RemoteReceiverServerListener {
        @Override
        protected void onStart() {
            // no‑op for test
        }

        @Override
        protected void onStop() {
            // no‑op for test
        }
    }

    @Test
    public void testCreateClient() throws Exception {
        // Arrange
        Socket mockSocket = Mockito.mock(Socket.class);
        String expectedId = "client-42";

        RemoteReceiverServerListener listener = new TestListener();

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
