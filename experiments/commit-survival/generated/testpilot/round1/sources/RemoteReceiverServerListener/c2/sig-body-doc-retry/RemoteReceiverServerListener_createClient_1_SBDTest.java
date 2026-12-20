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
 * Tests the {@code createClient(String, Socket)} method of
 * {@link RemoteReceiverServerListener}.
 */
public class RemoteReceiverServerListener_createClient_1_SBDTest {

    /**
     * Verifies that {@code createClient} returns a {@link RemoteReceiverStreamClient}
     * whose internal {@code id} and {@code socket} fields are correctly initialised.
     */
    @Test
    public void testCreateClient() throws Exception {
        // arrange
        final String expectedId = "client-123";
        Socket mockSocket = Mockito.mock(Socket.class);
        ServerSocket mockServerSocket = Mockito.mock(ServerSocket.class);

        // RemoteReceiverServerListener is abstract – create a minimal concrete subclass
        RemoteReceiverServerListener listener = new RemoteReceiverServerListener(mockServerSocket) {
            // The abstract class may require lifecycle callbacks – provide no‑op implementations
            @Override
            public void onStart() {
                // no‑op
            }

            @Override
            public void onStop() {
                // no‑op
            }

            // If additional abstract methods exist in newer versions, they can be added here
        };

        // act
        RemoteReceiverClient client = listener.createClient(expectedId, mockSocket);

        // assert – type
        assertNotNull("client must not be null", client);
        assertThat("client must be a RemoteReceiverStreamClient",
                client, instanceOf(RemoteReceiverStreamClient.class));

        // assert – internal state via reflection
        Class<?> clientClass = client.getClass();

        Field idField = clientClass.getDeclaredField("id");
        idField.setAccessible(true);
        Object actualId = idField.get(client);
        assertEquals("client id must match the supplied id", expectedId, actualId);

        Field socketField = clientClass.getDeclaredField("socket");
        socketField.setAccessible(true);
        Object actualSocket = socketField.get(client);
        assertSame("client socket must be the supplied socket", mockSocket, actualSocket);
    }
}
