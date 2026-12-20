package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.ServerSocket;

import static org.junit.Assert.*;

public class AbstractServerSocketAppender_createServerListener_2_SBTest {

    /**
     * Concrete subclass that exposes the protected {@code createServerListener} method.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        // AbstractServerSocketAppender requires a concrete implementation of start/stop.
        @Override
        public void start() {
            // no‑op for the test
        }

        @Override
        public void stop() {
            // no‑op for the test
        }

        /**
         * Public wrapper that simply delegates to the protected method in the super‑class.
         */
        public ServerListener<RemoteReceiverClient> invokeCreateServerListener(ServerSocket socket) {
            return super.createServerListener(socket);
        }
    }

    @Test
    public void testCreateServerListener() throws Exception {
        // Arrange: a mock ServerSocket and a concrete appender instance
        ServerSocket mockSocket = Mockito.mock(ServerSocket.class);
        TestAppender appender = new TestAppender();

        // Act: invoke the protected method via the public wrapper
        ServerListener<RemoteReceiverClient> listener = appender.invokeCreateServerListener(mockSocket);

        // Assert: the listener is not null and is of the expected concrete type
        assertNotNull("Listener should not be null", listener);
        assertTrue("Listener should be an instance of RemoteReceiverServerListener",
                listener instanceof AbstractServerSocketAppender.RemoteReceiverServerListener);

        // Additionally, verify that the listener holds the same ServerSocket instance.
        // The RemoteReceiverServerListener stores the socket in a private final field named 'socket'.
        // We access it via reflection to be thorough.
        java.lang.reflect.Field socketField = listener.getClass().getDeclaredField("socket");
        socketField.setAccessible(true);
        Object storedSocket = socketField.get(listener);
        assertSame("The listener must retain the ServerSocket passed to createServerListener",
                mockSocket, storedSocket);
    }
}
