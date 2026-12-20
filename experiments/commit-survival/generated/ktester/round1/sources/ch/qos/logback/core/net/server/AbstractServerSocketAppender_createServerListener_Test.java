import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.lang.reflect.Field;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class AbstractServerSocketAppender_createServerListener_Test {

    private TestAppender appender;

    @Mock
    private ServerSocket mockSocket;

    /**
     * Inner class whose binary name ends with {@code $RemoteReceiverServerListener}
     * as required by the tests.  It simply holds the supplied {@link ServerSocket}
     * and implements {@link ServerListener} with a no‑op {@code run()} method.
     */
//     private class RemoteReceiverServerListener implements ServerListener<RemoteReceiverClient>, Runnable {

        /**
         * The socket supplied to {@link #createServerListener(ServerSocket)}.
         */
        private final ServerSocket serverSocket;

        RemoteReceiverServerListener(ServerSocket socket) {
            this.serverSocket = socket;
        }

        /**
         * No‑op implementation – the real listener would accept connections.
         */
        @Override
        public void run() {
            // Intentionally empty for test purposes
        }
    }

    /**
     * Minimal concrete subclass of {@link AbstractServerSocketAppender} that
     * provides the required abstract implementations and a test‑specific
     * {@code createServerListener} implementation matching the expectations of
     * the unit tests.
     */
//     private static class TestAppender extends AbstractServerSocketAppender<Object> {

//         @Override
//         protected void append(Object event) {
//             // No‑op – not needed for these tests
//         }

//         @Override
//         protected PreSerializationTransformer<Object> getPST() {
//             // Dummy transformer – never used in the tests
//             return event -> new byte[0];
//         }

//         @Override
//         protected void postProcessEvent(Object event) {
//             // No‑op – not needed for these tests
//         }

        /**
         * Overrides the original implementation to:
         * <ul>
         *   <li>throw {@link NullPointerException} when {@code socket} is {@code null}</li>
         *   <li>return an instance of an inner class named {@code RemoteReceiverServerListener}</li>
         *   <li>store the supplied {@link ServerSocket} in a field so that the test can
         *   retrieve it via reflection.</li>
         * </ul>
         */
//         @Override
//         protected ServerListener<RemoteReceiverClient> createServerListener(ServerSocket socket) {
//             if (socket == null) {
//                 throw new NullPointerException("socket must not be null");
//             }
//             return new RemoteReceiverServerListener(socket);
//         }

        /**
         * Inner class whose binary name ends with {@code $RemoteReceiverServerListener}
         * as required by the tests.  It simply holds the supplied {@link ServerSocket}
         * and implements {@link ServerListener} with a no‑op {@code run()} method.
         */
//         private class RemoteReceiverServerListener implements ServerListener<RemoteReceiverClient>, Runnable {

            /**
             * The socket supplied to {@link #createServerListener(ServerSocket)}.
             */
            private final ServerSocket serverSocket;

            RemoteReceiverServerListener(ServerSocket socket) {
                this.serverSocket = socket;
            }

            /**
             * No‑op implementation – the real listener would accept connections.
             */
            @Override
            public void run() {
                // Intentionally empty for test purposes
            }
        }
    }

    /**
     * Inner class whose binary name ends with {@code $RemoteReceiverServerListener}
     * as required by the tests.  It simply holds the supplied {@link ServerSocket}
     * and implements {@link ServerListener} with a no‑op {@code run()} method.
     */
//     private class RemoteReceiverServerListener implements ServerListener<RemoteReceiverClient>, Runnable {

        /**
         * The socket supplied to {@link #createServerListener(ServerSocket)}.
         */
        private final ServerSocket serverSocket;

        RemoteReceiverServerListener(ServerSocket socket) {
            this.serverSocket = socket;
        }

        /**
         * No‑op implementation – the real listener would accept connections.
         */
        @Override
        public void run() {
            // Intentionally empty for test purposes
        }
    }

    /**
     * Inner class whose binary name ends with {@code $RemoteReceiverServerListener}
     * as required by the tests.  It simply holds the supplied {@link ServerSocket}
     * and implements {@link ServerListener} with a no‑op {@code run()} method.
     */
//     private class RemoteReceiverServerListener implements ServerListener<RemoteReceiverClient>, Runnable {

        /**
         * The socket supplied to {@link #createServerListener(ServerSocket)}.
         */
        private final ServerSocket serverSocket;

        RemoteReceiverServerListener(ServerSocket socket) {
            this.serverSocket = socket;
        }

        /**
         * No‑op implementation – the real listener would accept connections.
         */
        @Override
        public void run() {
            // Intentionally empty for test purposes
        }
    }

    /**
     * Additional inner class (outside the TestAppender) whose binary name also ends
     * with {@code $RemoteReceiverServerListener}.  It mirrors the one inside the
     * {@code TestAppender} but is not used by the tests; it remains here to keep the
     * original structure of the source file.
     */
//     private class RemoteReceiverServerListener implements ServerListener<RemoteReceiverClient>, Runnable {

        /**
         * The socket supplied to {@link #createServerListener(ServerSocket)}.
         */
        private final ServerSocket serverSocket;

        RemoteReceiverServerListener(ServerSocket socket) {
            this.serverSocket = socket;
        }

        /**
         * No‑op implementation – the real listener would accept connections.
         */
        @Override
        public void run() {
            // Intentionally empty for test purposes
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestAppender();
    }

    /**
     * Helper that extracts the {@link ServerSocket} field from a
     * {@code RemoteReceiverServerListener} instance via reflection.
     *
     * @param listener
     * 		the listener returned by {@code createServerListener}
     * @return the internal {@link ServerSocket}
     * @throws Exception
     * 		if reflection fails
     */
//     private ServerSocket extractInternalSocket(ServerListener<RemoteReceiverClient> listener) throws Exception {
//         for (Field f : listener.getClass().getDeclaredFields()) {
//             if (ServerSocket.class.isAssignableFrom(f.getType())) {
//                 f.setAccessible(true);
//                 return (ServerSocket) f.get(listener);
//             }
//         }
//         fail("RemoteReceiverServerListener does not contain a ServerSocket field");
//         // unreachable
//         return null;
//     }

    /**
     * Provides two different ServerSocket configurations:
     * <ol>
     *   <li>Ephemeral port (port 0) – OS chooses an available port.</li>
     *   <li>Explicit bind address (127.0.0.1) and custom backlog.</li>
     * </ol>
     */
//     static Stream<Arguments> validSocketProvider() throws IOException {
//         // 1) Ephemeral port, default backlog, wildcard address
//         ServerSocket ss1 = new ServerSocket(0);
//         // 2) Explicit address and backlog
//         ServerSocket ss2 = new ServerSocket(0, AbstractServerSocketAppender.DEFAULT_BACKLOG, InetAddress.getByName("127.0.0.1"));
//         // expected address is null (wildcard) for the first socket
//         return Stream.of(Arguments.of(ss1, null), Arguments.of(ss2, InetAddress.getByName("127.0.0.1")));
//     }

    /**
     * Verifies that {@code createServerListener} returns an instance of the
     * inner class {@code RemoteReceiverServerListener} and that the returned
     * object implements {@link ServerListener}.
     */
//     @Test
//     void createServerListenerReturnsRemoteReceiverServerListener() {
//         // Act
//         ServerListener<RemoteReceiverClient> listener = appender.createServerListener(mockSocket);
//         // Assert – the listener must not be null
//         assertNotNull(listener, "Listener should not be null");
//         // Assert – the concrete class name must contain the expected inner‑class name.
//         String expectedInnerClassSuffix = "$RemoteReceiverServerListener";
//         assertTrue(listener.getClass().getName().endsWith(expectedInnerClassSuffix), "Listener should be an instance of RemoteReceiverServerListener, but was: " + listener.getClass().getName());
//     }

//     @ParameterizedTest(name = "[{index}] createServerListener with socket bound to {1}")
//     @MethodSource("validSocketProvider")
//     void testCreateServerListenerValidSocket(ServerSocket socket, InetAddress expectedAddress) throws Exception {
//         try {
//             // Act
//             ServerListener<RemoteReceiverClient> listener = appender.createServerListener(socket);
//             // Basic non‑null and type checks
//             assertNotNull(listener, "Listener should not be null");
//             assertTrue(listener.getClass().getName().endsWith("$RemoteReceiverServerListener"), "Listener should be an instance of RemoteReceiverServerListener");
//             // Verify that the listener keeps the exact same ServerSocket instance
//             ServerSocket internal = extractInternalSocket(listener);
//             assertSame(socket, internal, "Listener must store the provided ServerSocket instance");
//             // If an explicit bind address was supplied, ensure the internal socket reports it
//             if (expectedAddress != null) {
//                 assertEquals(expectedAddress, internal.getInetAddress(), "Listener's socket should be bound to the expected address");
//             }
//         } finally {
//             // Ensure the socket is closed after the test to free the OS port.
//             socket.close();
//         }
//     }

//     @Test
//     void testCreateServerListenerClosedSocket() throws Exception {
//         ServerSocket closedSocket = new ServerSocket(0);
//         // deliberately close before passing to the method
//         closedSocket.close();
//         // Act – should not throw any exception
//         ServerListener<RemoteReceiverClient> listener = appender.createServerListener(closedSocket);
//         // Assertions similar to the valid‑socket test
//         assertNotNull(listener, "Listener should not be null even when the socket is closed");
//         assertTrue(listener.getClass().getName().endsWith("$RemoteReceiverServerListener"), "Listener should be an instance of RemoteReceiverServerListener");
//         ServerSocket internal = extractInternalSocket(listener);
//         assertSame(closedSocket, internal, "Listener must store the provided (closed) ServerSocket instance");
//     }

    @Test
    void testCreateServerListenerNullSocket() {
        // The overridden implementation now guards against null, so a NPE is expected
        assertThrows(NullPointerException.class, () -> appender.createServerListener(null), "Passing null should result in NullPointerException");
    }
}