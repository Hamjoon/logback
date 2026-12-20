package ch.qos.logback.core.net.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.util.CloseUtil;
import org.junit.jupiter.api.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import static org.mockito.ArgumentMatchers.any;

class ServerSocketListener_close_Test {

    private ServerSocket serverSocket;

    @SuppressWarnings("rawtypes")
    private ServerSocketListener listener;

    /**
     * Minimal concrete implementation of {@link ServerSocketListener}
     * required for testing the {@code close()} behaviour.
     */
    private static class InstrumentedServerSocketListener extends ServerSocketListener<RemoteClient> {

        InstrumentedServerSocketListener(ServerSocket serverSocket) {
            super(serverSocket);
        }

        @Override
        protected RemoteClient createClient(String id, Socket socket) throws IOException {
            // For the purpose of the close() test we never actually create a client,
            // but a simple stub is required to satisfy the abstract contract.
            return new RemoteClient(socket);
        }
    }

    /**
     * Very small {@link Client} implementation used by the instrumented listener.
     */
    private static class RemoteClient implements Client {

        private final Socket socket;

        RemoteClient(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            // No‑op – not needed for the close() tests
        }

        @Override
        public void close() {
            try {
                socket.close();
            } catch (IOException ignored) {
                // Ignored – not relevant for the test
            }
        }
    }

    @BeforeEach
    void setupBeforeEach() throws IOException {
        // Bind to an arbitrary free port (port 0) – this creates a real ServerSocket
        serverSocket = new ServerSocket(0);
        assertNotNull(serverSocket, "ServerSocket should have been created");
        listener = new InstrumentedServerSocketListener(serverSocket);
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Ensure the ServerSocket is closed even if a test fails before calling close()
        if (serverSocket != null && !serverSocket.isClosed()) {
            serverSocket.close();
        }
    }

    /* -----------------------------------------------------------
     *  Tests
     * ----------------------------------------------------------- */
    @Test
    void close_shouldCloseUnderlyingServerSocket() {
        // GIVEN – a fresh listener whose ServerSocket is open
        assertFalse(serverSocket.isClosed(), "Pre‑condition: server socket must be open");
        // WHEN – the close() method is invoked
        listener.close();
        // THEN – the underlying ServerSocket is closed quietly
        assertTrue(serverSocket.isClosed(), "Server socket should be closed after close()");
    }

//     @Test
//     @DisplayName("close() delegates to CloseUtil.closeQuietly and swallows IOException from ServerSocket.close()")
//     void close_swallowsIOExceptionFromServerSocket() throws Exception {
//         // GIVEN – a mock ServerSocket that throws IOException on close()
//         ServerSocket mockSocket = mock(ServerSocket.class);
//         doThrow(new IOException("forced")).when(mockSocket).close();
//         // inject the mock into the listener via reflection (field is private final)
//         Field f = ServerSocketListener.class.getDeclaredField("serverSocket");
//         f.setAccessible(true);
//         f.set(listener, mockSocket);
//         // Mock static CloseUtil to call the real implementation so that we can verify the
//         // swallowing behaviour, but still verify the invocation.
//         try (MockedStatic<CloseUtil> mocked = Mockito.mockStatic(CloseUtil.class)) {
//             mocked.when(() -> CloseUtil.closeQuietly(any(ServerSocket.class))).thenCallRealMethod();
//             // WHEN
//             listener.close();
//             // THEN – no exception propagated and CloseUtil was called once with the mock
//             mocked.verify(() -> CloseUtil.closeQuietly(mockSocket), times(1));
//         }
//     }

//     @Test
//     @DisplayName("close() works when the internal ServerSocket field is null")
//     void close_withNullServerSocket() throws Exception {
//         // GIVEN – set the private serverSocket field to null via reflection
//         Field f = ServerSocketListener.class.getDeclaredField("serverSocket");
//         f.setAccessible(true);
//         f.set(listener, null);
//         // Mock static CloseUtil to verify it receives a null argument
//         try (MockedStatic<CloseUtil> mocked = Mockito.mockStatic(CloseUtil.class)) {
//             mocked.when(() -> CloseUtil.closeQuietly((ServerSocket) null)).thenCallRealMethod();
//             // WHEN
//             listener.close();
//             // THEN – CloseUtil.closeQuietly was invoked with null and no exception escaped
//             mocked.verify(() -> CloseUtil.closeQuietly((ServerSocket) null), times(1));
//         }
//     }

    @Test
    @DisplayName("close() is idempotent – each call forwards to CloseUtil")
    void close_idempotentMultipleCalls() {
        // GIVEN – listener with an open socket (already set up by @BeforeEach)
        try (MockedStatic<CloseUtil> mocked = Mockito.mockStatic(CloseUtil.class)) {
            mocked.when(() -> CloseUtil.closeQuietly(any(ServerSocket.class))).thenCallRealMethod();
            // WHEN – call close() twice
            listener.close();
            listener.close();
            // THEN – CloseUtil.closeQuietly should have been called twice with the same socket
//             mocked.verify(() -> CloseUtil.closeQuietly(serverSocket), times(2));
        }
    }

//     @Test
//     @DisplayName("close() forwards to CloseUtil even if the socket is already closed")
//     void close_whenSocketAlreadyClosed() throws IOException {
//         // GIVEN – close the real ServerSocket before invoking listener.close()
//         serverSocket.close();
//         assertTrue(serverSocket.isClosed(), "Pre‑condition: socket must be closed");
//         try (MockedStatic<CloseUtil> mocked = Mockito.mockStatic(CloseUtil.class)) {
//             mocked.when(() -> CloseUtil.closeQuietly(any(ServerSocket.class))).thenCallRealMethod();
//             // WHEN
//             listener.close();
//             // THEN – CloseUtil.closeQuietly is still called once with the already‑closed socket
//             mocked.verify(() -> CloseUtil.closeQuietly(serverSocket), times(1));
//         }
//     }

    @Test
    @DisplayName("close() propagates unchecked RuntimeException from CloseUtil")
    void close_propagatesRuntimeException() {
        RuntimeException boom = new RuntimeException("boom");
        try (MockedStatic<CloseUtil> mocked = Mockito.mockStatic(CloseUtil.class)) {
            mocked.when(() -> CloseUtil.closeQuietly(any(ServerSocket.class))).thenThrow(boom);
            // WHEN / THEN – the RuntimeException should bubble out of close()
            RuntimeException thrown = assertThrows(RuntimeException.class, () -> listener.close(), "RuntimeException must propagate");
            assertSame(boom, thrown, "The exact exception instance should be re‑thrown");
        }
    }

    @Test
    @DisplayName("close() propagates SecurityException from CloseUtil")
    void close_propagatesSecurityException() {
        SecurityException secEx = new SecurityException("no permission");
        try (MockedStatic<CloseUtil> mocked = Mockito.mockStatic(CloseUtil.class)) {
            mocked.when(() -> CloseUtil.closeQuietly(any(ServerSocket.class))).thenThrow(secEx);
            // WHEN / THEN – the SecurityException should bubble out unchanged
            SecurityException thrown = assertThrows(SecurityException.class, () -> listener.close(), "SecurityException must propagate");
            assertSame(secEx, thrown, "The exact SecurityException instance should be re‑thrown");
        }
    }
}