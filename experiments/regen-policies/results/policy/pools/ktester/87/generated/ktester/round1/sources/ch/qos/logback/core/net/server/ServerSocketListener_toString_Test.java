import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketAddress;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ServerSocketListener_toString_Test {

    private ServerSocket serverSocket;

    @SuppressWarnings("rawtypes")
//     private ServerSocketListener listener;

    /**
     * Simple {@link ServerSocketListener.Client} implementation that just holds a socket.
     */
//     private static class DummyClient implements ServerSocketListener.Client {

        private final Socket socket;

        DummyClient(Socket socket) {
            this.socket = socket;
        }

//         @Override
//         public void close() {
//             try {
//                 socket.close();
//             } catch (IOException ignored) {
//                 // ignored for test purposes
//             }
//         }

        // {@link Client} extends {@link Runnable}, so we provide a no‑op run().
//         @Override
//         public void run() {
//             // no operation needed for these tests
//         }
    }

    /**
     * Minimal concrete implementation of {@link ServerSocketListener}
     * used only for exercising {@code toString()}.
     */
//     private static class TestServerSocketListener extends ServerSocketListener<ServerSocketListener.Client> {

        TestServerSocketListener(ServerSocket serverSocket) {
            super(serverSocket);
        }

//         @Override
//         protected ServerSocketListener.Client createClient(String id, Socket socket) throws IOException {
//             // Not needed for the toString tests; return a dummy client.
//             return new DummyClient(socket);
//         }

        /**
         * Simple {@link ServerSocketListener.Client} implementation that just holds a socket.
         */
//         private static class DummyClient implements ServerSocketListener.Client {

            private final Socket socket;

            DummyClient(Socket socket) {
                this.socket = socket;
            }

//             @Override
//             public void close() {
//                 try {
//                     socket.close();
//                 } catch (IOException ignored) {
//                     // ignored for test purposes
//                 }
//             }

            // {@link Client} extends {@link Runnable}, so we provide a no‑op run().
//             @Override
//             public void run() {
//                 // no operation needed for these tests
//             }
        }
    }

    /**
     * Simple {@link ServerSocketListener.Client} implementation that just holds a socket.
     */
//     private static class DummyClient implements ServerSocketListener.Client {

        private final Socket socket;

        DummyClient(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void close() {
            try {
                socket.close();
            } catch (IOException ignored) {
                // ignored for test purposes
            }
        }

        // {@link Client} extends {@link Runnable}, so we provide a no‑op run().
        @Override
        public void run() {
            // no operation needed for these tests
        }
    }

    /**
     * Simple {@link ServerSocketListener.Client} implementation that just holds a socket.
     */
//     private static class DummyClient implements ServerSocketListener.Client {

        private final Socket socket;

        DummyClient(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void close() {
            try {
                socket.close();
            } catch (IOException ignored) {
                // ignored for test purposes
            }
        }

        // {@link Client} extends {@link Runnable}, so we provide a no‑op run().
        @Override
        public void run() {
            // no operation needed for these tests
        }
    }

    // no operation needed for these tests
    @BeforeEach
    void setupBeforeEach() throws IOException {
        // Create a real ServerSocket bound to an ephemeral port.
        serverSocket = new ServerSocket(0);
        assertNotNull(serverSocket, "ServerSocket should be created");
        // Instantiate a concrete subclass of the abstract ServerSocketListener.
        listener = new TestServerSocketListener(serverSocket);
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Close the listener first (it may close the underlying socket).
        if (listener != null) {
            listener.close();
        }
        // Ensure the ServerSocket is closed to free the port.
        if (serverSocket != null && !serverSocket.isClosed()) {
            serverSocket.close();
        }
    }

    @Test
    void toStringShouldReturnLocalSocketAddressString() {
        // The expected string is the result of ServerSocket#getLocalSocketAddress().
        SocketAddress expectedAddress = serverSocket.getLocalSocketAddress();
        String expected = expectedAddress.toString();
        String actual = listener.toString();
        assertEquals(expected, actual, "ServerSocketListener.toString() should return the local socket address as a string");
    }

    @Test
    void toStringShouldStillWorkAfterListenerClose() throws IOException {
        // Close the listener (which may close the underlying ServerSocket).
        listener.close();
        // Even after close, toString should still return the address that was bound.
        String expected = serverSocket.getLocalSocketAddress().toString();
        String actual = listener.toString();
        assertEquals(expected, actual, "toString() should remain functional after the listener has been closed");
    }

    /**
     * {@code ServerSocketListener} is constructed with a {@code null} ServerSocket.
     * The implementation dereferences the field, so a {@link NullPointerException}
     * is expected when {@code toString()} is invoked.
     */
//     @Test
//     void test_toString_nullServerSocket() {
//         ServerSocketListener nullSocketListener = new TestServerSocketListener(null);
//         assertThrows(NullPointerException.class, nullSocketListener::toString, "Calling toString() on a listener created with a null ServerSocket should throw NullPointerException");
//     }

    /**
     * Simulates an unbound socket by mocking {@link ServerSocket#getLocalSocketAddress()}
     * to return {@code null}. If the private helper {@code socketAddressToString}
     * handles a {@code null} argument gracefully (e.g., returns the literal string
     * {@code "null"}), then {@code toString()} should return that literal.
     */
//     @Test
//     void test_toString_unboundServerSocket() {
//         ServerSocket mockedSocket = mock(ServerSocket.class);
//         when(mockedSocket.getLocalSocketAddress()).thenReturn(null);
//         ServerSocketListener listenerWithUnboundSocket = new TestServerSocketListener(mockedSocket);
//         String actual = listenerWithUnboundSocket.toString();
//         assertEquals("null", actual, "When the underlying ServerSocket returns null from getLocalSocketAddress(), toString() should return the literal \"null\"");
//     }

    /**
     * The mocked {@link ServerSocket} throws a {@link SecurityException}
     * when {@code getLocalSocketAddress()} is called. The listener does not
     * catch this exception, so it should propagate unchanged.
     */
//     @Test
//     void test_toString_securityExceptionFromGetLocalSocketAddress() {
//         ServerSocket mockedSocket = mock(ServerSocket.class);
//         when(mockedSocket.getLocalSocketAddress()).thenThrow(new SecurityException("access denied"));
//         ServerSocketListener listenerWithSecurityException = new TestServerSocketListener(mockedSocket);
//         assertThrows(SecurityException.class, listenerWithSecurityException::toString, "A SecurityException thrown by getLocalSocketAddress() should propagate from toString()");
//     }

    /**
     * Verifies that the private {@code socketAddressToString} method returns the
     * literal string {@code "null"} when supplied a {@code null} address.
     * The test indirectly checks this behaviour via {@code toString()}.
     */
//     @Test
//     void test_toString_socketAddressToStringHandlesNullGracefully() {
//         ServerSocket mockedSocket = mock(ServerSocket.class);
//         when(mockedSocket.getLocalSocketAddress()).thenReturn(null);
//         ServerSocketListener listener = new TestServerSocketListener(mockedSocket);
//         String actual = listener.toString();
//         assertEquals("null", actual, "socketAddressToString should handle a null address by returning the literal \"null\"");
//     }
}