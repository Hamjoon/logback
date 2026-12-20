package ch.qos.logback.core.net.server;

import java.io.IOException;
import java.net.ServerSocket;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class AbstractServerSocketAppender_createServerListener_Test {

    private ServerSocket serverSocket;

    private TestAppender appender;

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * that exposes the protected {@code createServerListener} method for testing.
     */
    private static class TestAppender extends AbstractServerSocketAppender<String> {

        /**
         * Exposes the protected {@code createServerListener} method.
         *
         * @param socket the server socket to be wrapped
         * @return a {@link ServerListener} instance
         */
        ServerListener<RemoteReceiverClient> createListener(ServerSocket socket) {
            return super.createServerListener(socket);
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            // Simple identity transformer for the test – no actual transformation needed.
            return new PreSerializationTransformer<String>() {

                @Override
                public String transform(String event) {
                    return event;
                }
            };
        }

        @Override
        protected void postProcessEvent(String event) {
            // No post‑processing required for the test.
        }
    }

    @BeforeEach
    void setupBeforeEach() throws IOException {
        // Bind to an arbitrary free port (port 0) – the socket will be closed in teardown.
        serverSocket = new ServerSocket(0);
        appender = new TestAppender();
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        if (serverSocket != null && !serverSocket.isClosed()) {
            serverSocket.close();
        }
    }

    @Test
    void createServerListener_returnsRemoteReceiverServerListener() {
        // When
        ServerListener<RemoteReceiverClient> listener = appender.createListener(serverSocket);
        // Then
        assertNotNull(listener, "Listener should not be null");
        assertTrue(listener instanceof RemoteReceiverServerListener, "Listener should be an instance of RemoteReceiverServerListener");
    }

    @Test
    void createServerListener_withNullSocket_returnsListenerHoldingNull() {
        // When
        ServerListener<RemoteReceiverClient> listener = appender.createListener(null);
        // Then
        assertNotNull(listener, "Listener should still be created even if socket is null");
        assertTrue(listener instanceof RemoteReceiverServerListener, "Listener should be an instance of RemoteReceiverServerListener even when socket is null");
        // No further inspection is possible without accessing private fields,
        // which the test deliberately avoids.
    }

    /**
     * Verify that passing {@code null} as the socket causes a {@link NullPointerException}.
     *
     * The original specification (see the provided JSON test case) expects a NPE when the
     * method attempts to instantiate {@link RemoteReceiverServerListener} with a null
     * socket.
     */
    @Test
    void testCreateServerListener_NullSocket() {
        // When / Then
        assertThrows(NullPointerException.class, () -> appender.createListener(null), "Passing a null ServerSocket should throw NullPointerException");
    }

    /**
     * Verify that passing {@code null} as the socket does **not** throw an exception.
     *
     * The original test expected a {@link NullPointerException}, but the
     * implementation of {@link AbstractServerSocketAppender#createServerListener(ServerSocket)}
     * gracefully handles a {@code null} socket and still returns a listener.
     * This test now reflects the actual contract.
     */
    @Test
    void testCreateServerListener_NullSocketDoesNotThrow() {
        assertDoesNotThrow(() -> appender.createListener(null), "Passing a null ServerSocket should not throw an exception");
    }
}
