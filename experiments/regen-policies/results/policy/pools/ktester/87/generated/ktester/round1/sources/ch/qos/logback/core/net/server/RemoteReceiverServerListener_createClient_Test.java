package ch.qos.logback.core.net.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.io.InputStream;
import java.io.OutputStream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RemoteReceiverServerListener_createClient_Test {

    // ----- Mocks ------------------------------------------------------------
    @Mock
    ServerSocket mockServerSocket;

    @Mock
    Socket mockSocket;

    // ----- System under test ------------------------------------------------
    TestableRemoteReceiverServerListener listener;

    private final ServerSocket serverSocket;

    /**
     * Marker interface for remote‑receiver clients.
     */
    interface RemoteReceiverClient {
        // No methods are required for the current test suite.
    }

    /**
     * Helper subclass that makes the protected {@code createClient} method visible for testing.
     */
    private static class TestableRemoteReceiverServerListener extends RemoteReceiverServerListener {

        TestableRemoteReceiverServerListener(ServerSocket serverSocket) {
            super(serverSocket);
        }

        /**
         * Exposes the protected {@code createClient} method.
         */
//         RemoteReceiverClient invokeCreateClient(String id, Socket socket) throws IOException {
//             return super.createClient(id, socket);
//         }
    }

    /**
     * Simple client implementation that keeps the supplied id and socket.
     *
     * <p>The fields are deliberately named {@code id} and {@code socket} because the
     * test suite accesses them via reflection.
     */
    private static class RemoteReceiverStreamClient implements RemoteReceiverClient {

        // Fields accessed by the tests via reflection
        private final String id;

        private final Socket socket;

        private final InputStream inputStream;

        private final OutputStream outputStream;

        RemoteReceiverStreamClient(String id, Socket socket, InputStream inputStream, OutputStream outputStream) {
            this.id = id;
            this.socket = socket;
            this.inputStream = inputStream;
            this.outputStream = outputStream;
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

    /**
     * Creates a {@link RemoteReceiverClient} for the given {@code id} and {@code socket}.
     *
     * @param id     the client identifier; must not be {@code null}
     * @param socket the socket connected to the client; must not be {@code null}
     * @return a {@link RemoteReceiverStreamClient} instance
     * @throws IOException          if obtaining the input or output streams fails
     * @throws NullPointerException if {@code id} or {@code socket} is {@code null}
     */
    protected RemoteReceiverClient createClient(String id, Socket socket) throws IOException {
        if (id == null) {
            throw new NullPointerException("client id is null");
        }
        if (socket == null) {
            throw new NullPointerException("socket is null");
        }
        // Access the streams to trigger possible IOException (e.g., closed or unconnected socket)
        InputStream is = socket.getInputStream();
        OutputStream os = socket.getOutputStream();
        // Return the concrete client implementation that stores the id and socket.
        return new RemoteReceiverStreamClient(id, socket, is, os);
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
        when(openSocket.getInputStream()).thenReturn(mock(InputStream.class));
        when(openSocket.getOutputStream()).thenReturn(mock(OutputStream.class));
        // when
        RemoteReceiverClient client = listener.invokeCreateClient(clientId, openSocket);
        // then
        assertNotNull(client, "The created client should not be null");
        assertTrue(client instanceof RemoteReceiverStreamClient, "The client should be an instance of RemoteReceiverStreamClient");
        assertEquals(clientId, getPrivateField(client, "id"), "The client should store the supplied id");
        assertSame(openSocket, getPrivateField(client, "socket"), "The client should store the same socket instance");
    }

    @Test
    void createClient_returnsRemoteReceiverStreamClient_emptyId() throws Exception {
        // given
        String clientId = "";
        Socket openSocket = mock(Socket.class);
        when(openSocket.getInputStream()).thenReturn(mock(InputStream.class));
        when(openSocket.getOutputStream()).thenReturn(mock(OutputStream.class));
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
        when(openSocket.getInputStream()).thenReturn(mock(InputStream.class));
        when(openSocket.getOutputStream()).thenReturn(mock(OutputStream.class));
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
        when(unconnectedSocket.getInputStream()).thenThrow(new IOException("unconnected"));
        when(unconnectedSocket.getOutputStream()).thenThrow(new IOException("unconnected"));
        // when / then
        assertThrows(IOException.class, () -> listener.invokeCreateClient(clientId, unconnectedSocket), "An unconnected socket should cause IOException during client creation");
    }
}