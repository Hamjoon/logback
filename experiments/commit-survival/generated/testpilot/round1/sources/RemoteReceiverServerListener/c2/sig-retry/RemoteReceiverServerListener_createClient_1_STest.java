package ch.qos.logback.core.net.server;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Tests for {@link RemoteReceiverServerListener#createClient(String, Socket)}.
 */
public class RemoteReceiverServerListener_createClient_1_STest {

    @Test
    public void testCreateClient() throws Exception {
        // ------------------------------------------------------------
        // Arrange – mock a Socket that supplies empty streams
        // ------------------------------------------------------------
        Socket mockSocket = Mockito.mock(Socket.class);
        Mockito.when(mockSocket.getInputStream())
               .thenReturn(new ByteArrayInputStream(new byte[0]));
        Mockito.when(mockSocket.getOutputStream())
               .thenReturn(new ByteArrayOutputStream());

        // ------------------------------------------------------------
        // Arrange – mock a ServerSocket required by the listener's ctor
        // ------------------------------------------------------------
        ServerSocket mockServerSocket = Mockito.mock(ServerSocket.class);

        // ------------------------------------------------------------
        // Arrange – concrete listener (RemoteReceiverServerListener is abstract)
        // ------------------------------------------------------------
        RemoteReceiverServerListener listener = new RemoteReceiverServerListener(mockServerSocket) {
            // The abstract class implements ServerSocketListener, which defines
            // onStart, onStop, onException and onAccept.  Provide no‑op
            // implementations for the purpose of this test.
            @Override public void onStart() {}
            @Override public void onStop() {}
            @Override public void onException(Throwable t) {}
            @Override public void onAccept(Socket socket) {}
        };

        // ------------------------------------------------------------
        // Act – invoke the protected method via the concrete subclass
        // ------------------------------------------------------------
        RemoteReceiverClient client = listener.createClient("testClientId", mockSocket);

        // ------------------------------------------------------------
        // Assert – client is created and correctly initialised
        // ------------------------------------------------------------
        assertNotNull("createClient should not return null", client);
        // Verify the returned type
        assertThat(client, Matchers.instanceOf(RemoteReceiverClient.class));

        // The RemoteReceiverClient class stores the id in a private field named "id".
        // Use reflection to read it (the class does not expose a public getter).
        Field idField = client.getClass().getDeclaredField("id");
        idField.setAccessible(true);
        String actualId = (String) idField.get(client);
        assertEquals("Client id should be the one supplied to createClient",
                     "testClientId", actualId);

        // Verify that the socket's streams were accessed exactly once each.
        Mockito.verify(mockSocket, Mockito.times(1)).getInputStream();
        Mockito.verify(mockSocket, Mockito.times(1)).getOutputStream();
    }
}
