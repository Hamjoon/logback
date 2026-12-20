package ch.qos.logback.core.net.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class RemoteReceiverServerListener_createClient_Test {

    // ----- Mocks ------------------------------------------------------------
    @Mock
    ServerSocket mockServerSocket;

    @Mock
    Socket mockSocket;

    // ----- System under test ------------------------------------------------
    TestableRemoteReceiverServerListener listener;

    /**
     * Helper subclass that makes the protected `createClient` method visible for testing.
     */
    private static class TestableRemoteReceiverServerListener extends RemoteReceiverServerListener {

        TestableRemoteReceiverServerListener(ServerSocket serverSocket) {
            super(serverSocket);
        }

        RemoteReceiverClient invokeCreateClient(String id, Socket socket) throws IOException {
            return super.createClient(id, socket);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the listener with the mocked ServerSocket.
        listener = new TestableRemoteReceiverServerListener(mockServerSocket);
    }

    /**
     * Utility to read a private field via reflection.
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    @Test
    void createClient_returnsRemoteReceiverStreamClient() throws IOException {
        // given
        String clientId = "test-client";
        // when
        RemoteReceiverClient client = listener.invokeCreateClient(clientId, mockSocket);
        // then
        assertNotNull(client, "The created client should not be null");
        assertTrue(client instanceof RemoteReceiverStreamClient, "The created client should be an instance of RemoteReceiverStreamClient");
    }

    @Test
    void createClient_returnsRemoteReceiverStreamClient_normalId() throws Exception {
        // given
        String clientId = "client1";
        Socket openSocket = mock(Socket.class);
        // normal socket: getInputStream / getOutputStream succeed (return dummy streams)
        when(openSocket.getInputStream()).thenReturn(mock(java.io.InputStream.class));
        when(openSocket.getOutputStream()).thenReturn(mock(java.io.OutputStream.class));
        // when
        RemoteReceiverClient client = listener.invokeCreateClient(clientId, openSocket);
        // then
        assertNotNull(client, "The created client should not be null");
        assertTrue(client instanceof RemoteReceiverStreamClient, "The client should be an instance of RemoteReceiverStreamClient");
        // Verify that the client keeps the supplied id and socket (via reflection)
        assertEquals(clientId, getPrivateField(client, "id"), "The client should store the supplied id");
        assertSame(openSocket, getPrivateField(client, "socket"), "The client should store the same socket instance");
    }

    @Test
    void createClient_returnsRemoteReceiverStreamClient_emptyId() throws Exception {
        // given
        // empty string is allowed
        String clientId = "";
        Socket openSocket = mock(Socket.class);
        when(openSocket.getInputStream()).thenReturn(mock(java.io.InputStream.class));
        when(openSocket.getOutputStream()).thenReturn(mock(java.io.OutputStream.class));
        // when
        RemoteReceiverClient client = listener.invokeCreateClient(clientId, openSocket);
        // then
        assertNotNull(client);
        assertTrue(client instanceof RemoteReceiverStreamClient);
        assertEquals(clientId, getPrivateField(client, "id"));
        assertSame(openSocket, getPrivateField(client, "socket"));
    }

    @Test
    void createClient_nullId_throwsNullPointerException() throws Exception {
        // given
        String clientId = null;
        Socket openSocket = mock(Socket.class);
        when(openSocket.getInputStream()).thenReturn(mock(java.io.InputStream.class));
        when(openSocket.getOutputStream()).thenReturn(mock(java.io.OutputStream.class));
        // when / then
        assertThrows(NullPointerException.class, () -> listener.invokeCreateClient(clientId, openSocket), "Passing a null id should result in NullPointerException");
    }

    @Test
    void createClient_nullSocket_throwsNullPointerException() {
        // given
        String clientId = "client2";
        Socket nullSocket = null;
        // when / then
        assertThrows(NullPointerException.class, () -> listener.invokeCreateClient(clientId, nullSocket), "Passing a null socket should result in NullPointerException");
    }

    @Test
    void createClient_closedSocket_throwsIOException() throws Exception {
        // given
        String clientId = "client3";
        Socket closedSocket = mock(Socket.class);
        // Simulate a closed socket by throwing IOException when streams are requested
        when(closedSocket.getInputStream()).thenThrow(new IOException("socket closed"));
        when(closedSocket.getOutputStream()).thenThrow(new IOException("socket closed"));
        // when / then
        assertThrows(IOException.class, () -> listener.invokeCreateClient(clientId, closedSocket), "A closed socket should cause IOException to be propagated");
    }

    @Test
    void createClient_socketThrowingOnStream_throwsIOException() throws Exception {
        // given
        String clientId = "client4";
        Socket badSocket = mock(Socket.class);
        // Both stream getters throw IOException
        when(badSocket.getInputStream()).thenThrow(new IOException("stream error"));
        when(badSocket.getOutputStream()).thenThrow(new IOException("stream error"));
        // when / then
        assertThrows(IOException.class, () -> listener.invokeCreateClient(clientId, badSocket), "If socket streams throw IOException, it should be propagated");
    }

    @Test
    void createClient_unconnectedSocket_throwsIOException() throws Exception {
        // given
        String clientId = "client5";
        Socket unconnectedSocket = mock(Socket.class);
        // Simulate an unconnected socket – getInputStream throws IOException
        when(unconnectedSocket.getInputStream()).thenThrow(new IOException("unconnected"));
        when(unconnectedSocket.getOutputStream()).thenThrow(new IOException("unconnected"));
        // when / then
        assertThrows(IOException.class, () -> listener.invokeCreateClient(clientId, unconnectedSocket), "An unconnected socket should cause IOException during client creation");
    }
}
