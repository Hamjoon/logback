package ch.qos.logback.core.net.server;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.net.Socket;
import java.net.ServerSocket;
import java.lang.reflect.Method;
import java.lang.reflect.Field;

/**
 * Test for {@link RemoteReceiverServerListener#createClient(String, Socket)}.
 * The method is {@code protected}, therefore we invoke it via reflection.
 */
public class RemoteReceiverServerListener_createClient_1_STest {

    /**
     * Verifies that {@code createClient} returns a non‑null {@code RemoteReceiverClient}
     * whose internal {@code id} and {@code socket} fields match the arguments supplied.
     */
    @Test
    public void testCreateClient() throws Exception {
        // --------------------------------------------------------------------
        // Arrange
        // --------------------------------------------------------------------
        final String expectedId = "client-123";
        final Socket mockSocket = Mockito.mock(Socket.class);
        final ServerSocket mockServerSocket = Mockito.mock(ServerSocket.class);

        // RemoteReceiverServerListener is abstract – provide a minimal concrete
        // implementation that satisfies the compiler.  The abstract methods are
        // not exercised by this test, so empty bodies are sufficient.
        RemoteReceiverServerListener listener = new RemoteReceiverServerListener(mockServerSocket) {
            @Override
            public void onMessage(Object message) {
                // no‑op for test
            }

            @Override
            public void onClose() {
                // no‑op for test
            }

            @Override
            public void onException(Throwable t) {
                // no‑op for test
            }
        };

        // --------------------------------------------------------------------
        // Act – invoke the protected method via reflection
        // --------------------------------------------------------------------
        Method createClientMethod = RemoteReceiverServerListener.class
                .getDeclaredMethod("createClient", String.class, Socket.class);
        createClientMethod.setAccessible(true);
        Object client = createClientMethod.invoke(listener, expectedId, mockSocket);

        // --------------------------------------------------------------------
        // Assert – basic contract of the method
        // --------------------------------------------------------------------
        assertNotNull("createClient should not return null", client);

        // The concrete class should be RemoteReceiverClient
        assertEquals("Returned object should be a RemoteReceiverClient",
                "ch.qos.logback.core.net.server.RemoteReceiverClient",
                client.getClass().getName());

        // Verify that the internal 'id' field equals the supplied id
        Field idField = client.getClass().getDeclaredField("id");
        idField.setAccessible(true);
        Object actualId = idField.get(client);
        assertEquals("Client id should match the argument", expectedId, actualId);

        // Verify that the internal 'socket' field equals the supplied socket
        Field socketField = client.getClass().getDeclaredField("socket");
        socketField.setAccessible(true);
        Object actualSocket = socketField.get(client);
        assertSame("Client socket should be the same instance passed in", mockSocket, actualSocket);
    }
}
