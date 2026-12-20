package ch.qos.logback.core.net.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RemoteReceiverServerListener_createClient_Test {

    @Mock
    ServerSocket // used only for the constructor
    mockServerSocket;

    private RemoteReceiverServerListener listener;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the listener with a mocked ServerSocket.
        listener = new RemoteReceiverServerListener(mockServerSocket);
    }

    @Test
    void createsRemoteReceiverStreamClient() throws IOException {
        // given
        String clientId = "client-123";
        Socket mockSocket = mock(Socket.class);
        // Normal socket does not throw.
        when(mockSocket.isClosed()).thenReturn(false);
        // when
        RemoteReceiverClient client = listener.createClient(clientId, mockSocket);
        // then
        assertNotNull(client, "The created client should not be null");
        assertTrue(client instanceof RemoteReceiverStreamClient, "The created client should be an instance of RemoteReceiverStreamClient");
    }

    /* -------------------------------------------------------------
     *  Test group: null identifier
     * ------------------------------------------------------------- */
    @Test
    void testCreateClient_nullId() {
        // given
        String clientId = null;
        Socket mockSocket = mock(Socket.class);
        // when / then
        assertThrows(NullPointerException.class, () -> listener.createClient(clientId, mockSocket), "Passing a null client identifier should cause a NullPointerException");
    }

    /* -------------------------------------------------------------
     *  Test group: null socket
     * ------------------------------------------------------------- */
    @Test
    void testCreateClient_nullSocket() {
        // given
        String clientId = "client-1";
        Socket nullSocket = null;
        // when / then
        assertThrows(NullPointerException.class, () -> listener.createClient(clientId, nullSocket), "Passing a null Socket should cause a NullPointerException");
    }

    /* -------------------------------------------------------------
     *  Test group: closed socket
     * ------------------------------------------------------------- */
    @Test
    void testCreateClient_closedSocket() throws IOException {
        // given
        String clientId = "client-2";
        Socket closedSocket = mock(Socket.class);
        // Simulate a closed socket – many implementations of RemoteReceiverStreamClient
        // check isClosed() and throw an IOException.
        when(closedSocket.isClosed()).thenReturn(true);
        // Additionally, make getInputStream() throw to cover constructors that eagerly
        // obtain streams.
        when(closedSocket.getInputStream()).thenThrow(new IOException("Socket closed"));
        // when / then
        assertThrows(IOException.class, () -> listener.createClient(clientId, closedSocket), "Providing a closed Socket should result in an IOException");
    }

    /* -------------------------------------------------------------
     *  Test group: socket that throws IOException on stream access
     * ------------------------------------------------------------- */
    @Test
    void testCreateClient_socketThrowsIOException() throws IOException {
        // given
        String clientId = "client-3";
        Socket ioExceptionSocket = mock(Socket.class);
        // The constructor of RemoteReceiverStreamClient may call getInputStream()
        // or getOutputStream(); we force them to throw.
        when(ioExceptionSocket.getInputStream()).thenThrow(new IOException("I/O error"));
        when(ioExceptionSocket.getOutputStream()).thenThrow(new IOException("I/O error"));
        // when / then
        assertThrows(IOException.class, () -> listener.createClient(clientId, ioExceptionSocket), "If the Socket throws an IOException while the client is created, the exception should propagate");
    }
}
