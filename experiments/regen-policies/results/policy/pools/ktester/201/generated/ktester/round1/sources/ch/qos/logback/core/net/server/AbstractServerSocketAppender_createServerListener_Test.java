package ch.qos.logback.core.net.server;

import java.io.IOException;
import java.net.ServerSocket;
import org.junit.jupiter.api.*;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;

class AbstractServerSocketAppender_createServerListener_Test {

    private ServerSocket serverSocket;

    private TestAppender appender;

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * required to instantiate the abstract class.
     */
    private static class TestAppender extends AbstractServerSocketAppender<String> {

        @Override
        protected PreSerializationTransformer<String> getPST() {
            // simple identity transformer – sufficient for the test
            return event -> event;
        }

        @Override
        protected void postProcessEvent(String event) {
            // no‑op – not needed for this test
        }
    }

    @BeforeEach
    void setupBeforeEach() throws IOException {
        // Create a server socket bound to an arbitrary free port
        serverSocket = new ServerSocket(0);
        appender = new TestAppender();
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        if (serverSocket != null && !serverSocket.isClosed()) {
            serverSocket.close();
        }
    }

    /**
     * Recursively looks for a declared field with the given name in the supplied class
     * and its super‑classes.
     *
     * @param cls  the class to start the search from
     * @param name the field name to look for
     * @return the {@link Field} if found; {@code null} otherwise
     */
    private static Field findFieldRecursively(Class<?> cls, String name) {
        Class<?> current = cls;
        while (current != null) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException e) {
                // try the superclass
                current = current.getSuperclass();
            }
        }
        return null;
    }

    @Test
    void createServerListener_returnsRemoteReceiverServerListener() {
        // Act
        ServerListener<RemoteReceiverClient> listener = appender.createServerListener(serverSocket);
        // Assert
        assertNotNull(listener, "Listener should not be null");
        assertTrue(listener instanceof RemoteReceiverServerListener, "Listener should be an instance of RemoteReceiverServerListener");
        // The listener should retain the same ServerSocket instance; we verify that
        // the socket is still open (the listener does not close it during construction)
        assertFalse(serverSocket.isClosed(), "ServerSocket must remain open after listener creation");
    }

    /**
     * Ensure that passing a {@code null} {@link ServerSocket} does not cause an exception
     * and that the returned {@link RemoteReceiverServerListener} holds a {@code null}
     * reference to the socket.
     */
    @Test
    void createServerListener_withNullSocket_returnsListenerWithNullReference() throws Exception {
        // Act
        ServerListener<RemoteReceiverClient> listener = appender.createServerListener(null);
        // Assert basic contract
        assertNotNull(listener, "Listener should not be null even when socket is null");
        assertTrue(listener instanceof RemoteReceiverServerListener, "Listener should still be an instance of RemoteReceiverServerListener");
        // Use reflection to inspect the internal socket field.
        // The concrete class in Logback stores the socket in a private field that may be
        // declared in the class itself or in one of its super‑classes.  We therefore
        // search the class hierarchy for a field named "socket" or "serverSocket".
        Field socketField = findFieldRecursively(RemoteReceiverServerListener.class, "socket");
        if (socketField == null) {
            socketField = findFieldRecursively(RemoteReceiverServerListener.class, "serverSocket");
        }
        assertNotNull(socketField, "Expected internal socket field not found");
        socketField.setAccessible(true);
        Object internalSocket = socketField.get(listener);
        assertNull(internalSocket, "Internal socket reference should be null when null is supplied");
    }

    /**
     * Confirm that the object returned by {@code createServerListener}
     * implements {@link ServerListener} with the correct generic type.
     */
    @Test
    void createServerListener_returnType_isAssignableToServerListener() {
        // Act
        ServerListener<RemoteReceiverClient> listener = appender.createServerListener(serverSocket);
        // Assert
        assertNotNull(listener, "Listener must not be null");
        // Generic type information is erased at runtime, but the raw type must be
        // ServerListener, which is already guaranteed by the method signature.
        // The explicit check is kept for clarity.
        assertTrue(listener instanceof ServerListener, "Returned object must be assignable to ServerListener");
    }
}
