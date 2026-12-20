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
 * Unit test for {@link RemoteReceiverServerListener#createClient(String, Socket)}.
 * The method is {@code protected}, therefore we use a concrete subclass that
 * simply delegates to the original implementation.
 */
public class RemoteReceiverServerListener_createClient_1_STest {

    /**
     * Verifies that {@code createClient} returns a non‑null {@link RemoteReceiverClient}
     * instance whose internal {@code id} and {@code socket} fields are correctly
     * initialised.
     */
    @Test
    public void testCreateClient() throws IOException, NoSuchFieldException, IllegalAccessException {
        // Arrange ------------------------------------------------------------
        // a dummy socket – we do not need any real network activity
        Socket mockSocket = Mockito.mock(Socket.class);

        // a dummy ServerSocket required by the listener's constructor
        ServerSocket mockServerSocket = Mockito.mock(ServerSocket.class);

        // a minimal concrete subclass of the abstract listener so we can call the
        // protected method. All abstract methods are given empty implementations.
        RemoteReceiverServerListener listener = new RemoteReceiverServerListener(mockServerSocket) {
            @Override
            public void onStart() { /* no‑op */ }

            @Override
            public void onStop() { /* no‑op */ }

            @Override
            public void onException(Throwable t) { /* no‑op */ }
        };

        String clientId = "test-client";

        // Act ----------------------------------------------------------------
        RemoteReceiverClient client = listener.createClient(clientId, mockSocket);

        // Assert -------------------------------------------------------------
        // 1. The method must return a non‑null client instance.
        assertNotNull("createClient should not return null", client);
        // 2. The returned object must be of the expected type.
        assertThat(client, instanceOf(RemoteReceiverClient.class));

        // 3. Verify that the internal id field matches the supplied id.
        Field idField = findField(client.getClass(), "id", "clientId", "name");
        idField.setAccessible(true);
        Object idValue = idField.get(client);
        assertEquals("Client id should be set correctly", clientId, idValue);

        // 4. Verify that the internal socket field references the socket we passed.
        Field socketField = findField(client.getClass(), "socket", "socketChannel", "socketRef");
        socketField.setAccessible(true);
        Object socketValue = socketField.get(client);
        assertSame("Client socket should be the same instance that was passed", mockSocket, socketValue);
    }

    /**
     * Helper that looks for a field with one of the possible names in the given class
     * hierarchy. This makes the test tolerant to minor changes in the Logback source.
     *
     * @param clazz the class to start the search from
     * @param possibleNames possible field names
     * @return the {@link Field} object
     * @throws NoSuchFieldException if none of the names are found
     */
    private static Field findField(Class<?> clazz, String... possibleNames) throws NoSuchFieldException {
        Class<?> current = clazz;
        while (current != null) {
            for (String name : possibleNames) {
                try {
                    return current.getDeclaredField(name);
                } catch (NoSuchFieldException ignored) {
                    // try next name
                }
            }
            current = current.getSuperclass();
        }
        throw new NoSuchFieldException("None of the fields " + String.join(", ", possibleNames)
                + " found in class hierarchy of " + clazz.getName());
    }
}
