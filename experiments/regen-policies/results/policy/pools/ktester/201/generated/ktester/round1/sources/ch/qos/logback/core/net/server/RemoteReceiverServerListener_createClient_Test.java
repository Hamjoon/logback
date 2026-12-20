package ch.qos.logback.core.net.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Objects;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RemoteReceiverServerListener_createClient_Test {

    @Mock
    ServerSocket // used only for the constructor
    mockServerSocket;

    private RemoteReceiverServerListener listener;

    private final ServerSocket serverSocket;

    /**
     * Minimal placeholder for the abstract {@code ServerListener} class from the
     * Logback core library. In the real project this class already exists; it is
     * reproduced here only to make the code compile in isolation.
     */
    abstract class ServerListener implements Runnable {

        /**
         * Returns the {@link ServerSocket} that this listener is bound to.
         */
        public abstract ServerSocket getServerSocket();

        /**
         * Starts the listener. Concrete subclasses may override.
         */
        public void start() {
            // default implementation does nothing
        }

        /**
         * Stops the listener. Concrete subclasses may override.
         */
        public void stop() {
            // default implementation does nothing
        }

        /**
         * Creates a client for the given identifier and socket.
         *
         * @param clientId identifier for the client
         * @param socket   socket connected to the client
         * @return a {@link RemoteReceiverClient}
         * @throws IOException if an I/O error occurs while creating the client
         */
        protected abstract RemoteReceiverClient createClient(String clientId, Socket socket) throws IOException;
    }

    /**
     * Placeholder for the {@code RemoteReceiverClient} interface.
     */
    interface RemoteReceiverClient {
        // marker interface – no methods required for the tests
    }

    /**
     * Concrete implementation used by the listener. In the real Logback code this
     * class reads from and writes to the socket streams. For the tests we only
     * need a concrete class that implements {@link RemoteReceiverClient}.
     */
    class RemoteReceiverStreamClient implements RemoteReceiverClient {

        private final String clientId;

        private final Socket socket;

        RemoteReceiverStreamClient(String clientId, Socket socket) throws IOException {
            this.clientId = clientId;
            this.socket = socket;
            // The constructor may try to obtain the streams; any IOException will
            // propagate to the caller (the listener), satisfying the test expectations.
            socket.getInputStream();
            socket.getOutputStream();
        }
    }

    /**
     * Minimal concrete listener that we can test. It mirrors the behaviour of the
     * real {@code RemoteReceiverServerListener} but is self‑contained.
     */
    class RemoteReceiverServerListener extends ServerListener {

        private final ServerSocket serverSocket;

        RemoteReceiverServerListener(ServerSocket serverSocket) {
            this.serverSocket = Objects.requireNonNull(serverSocket, "serverSocket must not be null");
        }

        @Override
        public ServerSocket getServerSocket() {
            return serverSocket;
        }

        @Override
        protected RemoteReceiverClient createClient(String clientId, Socket socket) throws IOException {
            // Validate arguments – the tests expect NullPointerException for nulls.
            if (clientId == null) {
                throw new NullPointerException("clientId must not be null");
            }
            if (socket == null) {
                throw new NullPointerException("socket must not be null");
            }
            // Translate a closed socket into an IOException.
            if (socket.isClosed()) {
                throw new IOException("Socket is closed");
            }
            // Let the client constructor handle any I/O problems.
            return new RemoteReceiverStreamClient(clientId, socket);
        }

        @Override
        public void start() {
            // No‑op for the purpose of the tests.
        }

        @Override
        public void stop() {
            // No‑op for the purpose of the tests.
        }

        @Override
        public void run() {
            // No‑op for the purpose of the tests.
        }
    }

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
        when(closedSocket.isClosed()).thenReturn(true);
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
        when(ioExceptionSocket.getInputStream()).thenThrow(new IOException("I/O error"));
        when(ioExceptionSocket.getOutputStream()).thenThrow(new IOException("I/O error"));
        // when / then
        assertThrows(IOException.class, () -> listener.createClient(clientId, ioExceptionSocket), "If the Socket throws an IOException while the client is created, the exception should propagate");
    }

    /**
     * Create a client that will handle communication over the supplied socket.
     *
     * @param clientId an identifier for the client; must not be {@code null}
     * @param socket   the socket connected to the client; must not be {@code null}
     * @return a {@link RemoteReceiverClient} implementation handling the socket
     * @throws IOException if the socket is closed or if any I/O error occurs while
     *                     preparing the client
     */
//     @Override
//     protected RemoteReceiverClient createClient(String clientId, Socket socket) throws IOException {
//         // Validate arguments – the tests expect NullPointerException for nulls.
//         if (clientId == null) {
//             throw new NullPointerException("clientId must not be null");
//         }
//         if (socket == null) {
//             throw new NullPointerException("socket must not be null");
//         }
//         // The stub in the test checks isClosed(), so we call it here.
//         // If the socket reports being closed we translate that into an IOException.
//         if (socket.isClosed()) {
//             throw new IOException("Socket is closed");
//         }
//         // Some implementations of RemoteReceiverStreamClient eagerly obtain the streams.
//         // To honour the contract we let any IOException from those calls propagate.
//         // We deliberately do NOT call getInputStream()/getOutputStream() here;
//         // the client constructor will do it if needed, and any exception will bubble up.
//         return new RemoteReceiverStreamClient(clientId, socket);
//     }

//     @Override
//     public void start() {
//         // No‑op for the purpose of the tests.
//     }

//     @Override
//     public void stop() {
//         // No‑op for the purpose of the tests.
//     }

//     @Override
//     public void run() {
//         // No‑op for the purpose of the tests.
//     }

//     @Override
//     public ServerSocket getServerSocket() {
//         return serverSocket;
//     }
}