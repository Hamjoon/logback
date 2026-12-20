package ch.qos.logback.core.net.server;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.net.ServerSocket;
import ch.qos.logback.core.util.CloseUtil;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class ServerSocketListener_close_Test {

    private ServerSocket serverSocket;

    private ServerSocketListener<DummyClient> listener;

    /**
     * Simple {@link Client} implementation required only to instantiate the abstract listener.
     */
    private static class DummyClient implements Client {

        @Override
        public void run() {
        }

        @Override
        public void close() {
        }
    }

    /**
     * Minimal concrete subclass of {@link ServerSocketListener}.
     */
    private static class TestableServerSocketListener extends ServerSocketListener<DummyClient> {

        TestableServerSocketListener(ServerSocket serverSocket) {
            super(serverSocket);
        }

        @Override
        protected DummyClient createClient(String id, java.net.Socket socket) throws IOException {
            // Not used in the close() tests.
            return new DummyClient();
        }
    }

    @BeforeEach
    void setupBeforeEach() throws IOException {
        // Bind to an automatically allocated free port.
        serverSocket = new ServerSocket(0);
        Assertions.assertNotNull(serverSocket, "ServerSocket should be created");
        listener = new TestableServerSocketListener(serverSocket);
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Ensure the socket is closed to avoid resource leaks if the test fails.
        if (serverSocket != null && !serverSocket.isClosed()) {
            serverSocket.close();
        }
    }

    /* -------------------------------------------------------------
     *  Helper method to set the private final field via reflection.
     * ------------------------------------------------------------- */
    private static void setServerSocketField(ServerSocketListener<?> target, ServerSocket value) throws Exception {
        Field field = ServerSocketListener.class.getDeclaredField("serverSocket");
        field.setAccessible(true);
        field.set(target, value);
    }

    @Test
    void testCloseClosesServerSocket() {
        // Pre‑condition: the socket must be open.
        Assertions.assertFalse(serverSocket.isClosed(), "ServerSocket should be open before close()");
        // Invoke the method under test.
        listener.close();
        // Verify that the socket has been closed quietly.
        Assertions.assertTrue(serverSocket.isClosed(), "ServerSocket should be closed after close()");
    }

    @Test
    void testCloseInvokesCloseUtilExactlyOnce() {
        try (MockedStatic<CloseUtil> mockedCloseUtil = Mockito.mockStatic(CloseUtil.class)) {
            // Act
            listener.close();
            // Verify that CloseUtil.closeQuietly was called once with the exact ServerSocket instance.
            mockedCloseUtil.verify(() -> CloseUtil.closeQuietly(serverSocket), Mockito.times(1));
        }
    }

    @Test
    void testCloseHandlesIOExceptionFromServerSocket() throws Exception {
        // Create a ServerSocket that throws IOException on close().
        ServerSocket throwingSocket = new ServerSocket(0) {

            @Override
            public void close() throws IOException {
                throw new IOException("simulated IO error");
            }
        };
        // Replace the final field via reflection.
        setServerSocketField(listener, throwingSocket);
        try (MockedStatic<CloseUtil> mockedCloseUtil = Mockito.mockStatic(CloseUtil.class)) {
            // Act – should not propagate the IOException.
            listener.close();
            // Verify that CloseUtil.closeQuietly was still invoked once with the throwing socket.
            mockedCloseUtil.verify(() -> CloseUtil.closeQuietly(throwingSocket), Mockito.times(1));
        }
    }

    @Test
    void testCloseWithNullServerSocket() throws Exception {
        // Set the internal serverSocket field to null.
        setServerSocketField(listener, null);
        try (MockedStatic<CloseUtil> mockedCloseUtil = Mockito.mockStatic(CloseUtil.class)) {
            // Act – must not throw any exception.
            listener.close();
            // Verify that CloseUtil.closeQuietly received a null argument.
            mockedCloseUtil.verify(() -> CloseUtil.closeQuietly((ServerSocket) null), Mockito.times(1));
        }
    }

    @Test
    void testCloseIdempotentWhenSocketAlreadyClosed() throws Exception {
        // Close the socket beforehand (idempotent case).
        serverSocket.close();
        Assertions.assertTrue(serverSocket.isClosed(), "Pre‑condition: socket must be closed");
        try (MockedStatic<CloseUtil> mockedCloseUtil = Mockito.mockStatic(CloseUtil.class)) {
            // Act – should still call CloseUtil.closeQuietly.
            listener.close();
            mockedCloseUtil.verify(() -> CloseUtil.closeQuietly(serverSocket), Mockito.times(1));
        }
    }

    @Test
    void testClosePropagatesSecurityExceptionFromServerSocket() throws Exception {
        ServerSocket securityExceptionSocket = new ServerSocket(0) {

            @Override
            public void close() {
                throw new SecurityException("no permission");
            }
        };
        setServerSocketField(listener, securityExceptionSocket);
        // The SecurityException must bubble out of close().
        Assertions.assertThrows(SecurityException.class, listener::close, "SecurityException should propagate unchanged");
    }

    @Test
    void testClosePropagatesRuntimeExceptionFromCloseUtil() throws Exception {
        // Mock CloseUtil to throw an IllegalStateException.
        try (MockedStatic<CloseUtil> mockedCloseUtil = Mockito.mockStatic(CloseUtil.class)) {
            mockedCloseUtil.when(() -> CloseUtil.closeQuietly(Mockito.<ServerSocket>any())).thenThrow(new IllegalStateException("utility failure"));
            // Act & Assert – the IllegalStateException must propagate.
            IllegalStateException ex = Assertions.assertThrows(IllegalStateException.class, listener::close, "IllegalStateException from CloseUtil should propagate");
            Assertions.assertEquals("utility failure", ex.getMessage());
        }
    }

    @Test
    void testClosePropagatesErrorFromServerSocket() throws Exception {
        ServerSocket errorThrowingSocket = new ServerSocket(0) {

            @Override
            public void close() {
                throw new AssertionError("critical error");
            }
        };
        setServerSocketField(listener, errorThrowingSocket);
        // The AssertionError must propagate unchanged.
        AssertionError err = Assertions.assertThrows(AssertionError.class, listener::close, "Error thrown by ServerSocket.close should propagate");
        Assertions.assertEquals("critical error", err.getMessage());
    }
}
