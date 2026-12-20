package ch.qos.logback.core.net.server;

import java.net.ServerSocket;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.IOException;
import java.lang.reflect.Field;
import java.net.InetAddress;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class AbstractServerSocketAppender_createServerListener_Test {

    private TestAppender appender;

    @Mock
    private ServerSocket mockSocket;

    /**
     * A minimal concrete subclass of {@link AbstractServerSocketAppender}
     * that provides the required abstract implementations.  The generic type
     * parameter is {@link Object} because the concrete type is irrelevant for
     * the {@code createServerListener} method.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected void append(Object event) {
            // no‑op – not needed for this test
        }

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            // Return a dummy transformer; it will never be used in the test.
            // The transformer must return a byte[] as required by the interface.
            return event -> new byte[0];
        }

        @Override
        protected void postProcessEvent(Object event) {
            // no‑op – not needed for this test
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
     * @param listener the listener returned by {@code createServerListener}
     * @return the internal {@link ServerSocket}
     * @throws Exception if reflection fails
     */
    private ServerSocket extractInternalSocket(ServerListener<RemoteReceiverClient> listener) throws Exception {
        for (Field f : listener.getClass().getDeclaredFields()) {
            if (ServerSocket.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                return (ServerSocket) f.get(listener);
            }
        }
        fail("RemoteReceiverServerListener does not contain a ServerSocket field");
        // unreachable
        return null;
    }

    /**
     * Provides two different ServerSocket configurations:
     * <ol>
     *   <li>Ephemeral port (port 0) – OS chooses an available port.</li>
     *   <li>Explicit bind address (127.0.0.1) and custom backlog.</li>
     * </ol>
     */
    static Stream<Arguments> validSocketProvider() throws IOException {
        // 1) Ephemeral port, default backlog, wildcard address
        ServerSocket ss1 = new ServerSocket(0);
        // 2) Explicit address and backlog
        ServerSocket ss2 = new ServerSocket(0, AbstractServerSocketAppender.DEFAULT_BACKLOG, InetAddress.getByName("127.0.0.1"));
        return Stream.of(// expected address is null (wildcard)
        Arguments.of(ss1, null), Arguments.of(ss2, InetAddress.getByName("127.0.0.1")));
    }

    /**
     * Verifies that {@code createServerListener} returns an instance of the
     * inner class {@code RemoteReceiverServerListener} and that the returned
     * object implements {@link ServerListener}.
     */
    @Test
    void createServerListenerReturnsRemoteReceiverServerListener() {
        // Act
        ServerListener<RemoteReceiverClient> listener = appender.createServerListener(mockSocket);
        // Assert – the listener must not be null
        assertNotNull(listener, "Listener should not be null");
        // Assert – the concrete class name must contain the expected inner‑class name.
        // The inner class is package‑private, so we compare the fully‑qualified name.
        String expectedInnerClassSuffix = "$RemoteReceiverServerListener";
        assertTrue(listener.getClass().getName().endsWith(expectedInnerClassSuffix), "Listener should be an instance of RemoteReceiverServerListener, but was: " + listener.getClass().getName());
    }

    @ParameterizedTest(name = "[{index}] createServerListener with socket bound to {1}")
    @MethodSource("validSocketProvider")
    void testCreateServerListenerValidSocket(ServerSocket socket, InetAddress expectedAddress) throws Exception {
        try {
            // Act
            ServerListener<RemoteReceiverClient> listener = appender.createServerListener(socket);
            // Basic non‑null and type checks
            assertNotNull(listener, "Listener should not be null");
            assertTrue(listener.getClass().getName().endsWith("$RemoteReceiverServerListener"), "Listener should be an instance of RemoteReceiverServerListener");
            // Verify that the listener keeps the exact same ServerSocket instance
            ServerSocket internal = extractInternalSocket(listener);
            assertSame(socket, internal, "Listener must store the provided ServerSocket instance");
            // If an explicit bind address was supplied, ensure the internal socket reports it
            if (expectedAddress != null) {
                assertEquals(expectedAddress, internal.getInetAddress(), "Listener's socket should be bound to the expected address");
            }
        } finally {
            // Ensure the socket is closed after the test to free the OS port.
            socket.close();
        }
    }

    @Test
    void testCreateServerListenerClosedSocket() throws Exception {
        ServerSocket closedSocket = new ServerSocket(0);
        // deliberately close before passing to the method
        closedSocket.close();
        // Act – should not throw any exception
        ServerListener<RemoteReceiverClient> listener = appender.createServerListener(closedSocket);
        // Assertions similar to the valid‑socket test
        assertNotNull(listener, "Listener should not be null even when the socket is closed");
        assertTrue(listener.getClass().getName().endsWith("$RemoteReceiverServerListener"), "Listener should be an instance of RemoteReceiverServerListener");
        ServerSocket internal = extractInternalSocket(listener);
        assertSame(closedSocket, internal, "Listener must store the provided (closed) ServerSocket instance");
    }

    @Test
    void testCreateServerListenerNullSocket() {
        // The implementation does not guard against null, so a NPE is expected
        assertThrows(NullPointerException.class, () -> appender.createServerListener(null), "Passing null should result in NullPointerException");
    }
}
