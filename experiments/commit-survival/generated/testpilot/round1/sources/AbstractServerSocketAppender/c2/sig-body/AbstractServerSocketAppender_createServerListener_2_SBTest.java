package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.ServerSocket;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AbstractServerSocketAppender_createServerListener_2_SBTest {

    /**
     * Concrete subclass that simply exposes the protected {@code createServerListener}
     * method for testing.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        // expose the protected method via a public wrapper
        public ServerListener<Object> exposeCreateServerListener(ServerSocket socket) {
            return super.createServerListener(socket);
        }

        // -----------------------------------------------------------------
        // AbstractServerSocketAppender requires a concrete implementation of
        // createRemoteReceiverClient. For the purpose of this test the method
        // never gets called, so we can safely return {@code null}.
        // -----------------------------------------------------------------
        @Override
        protected RemoteReceiverClient createRemoteReceiverClient(java.net.Socket socket) {
            return null;
        }

        // The start/stop lifecycle methods are not needed for this unit test.
        @Override
        public void start() {
        }

        @Override
        public void stop() {
        }
    }

    @Test
    public void testCreateServerListener() {
        // Arrange: a mocked ServerSocket (no real network activity required)
        ServerSocket mockSocket = Mockito.mock(ServerSocket.class);

        // Act: invoke the method under test
        TestAppender appender = new TestAppender();
        ServerListener<Object> listener = appender.exposeCreateServerListener(mockSocket);

        // Assert: a non‑null listener of the expected inner type is returned
        assertNotNull("Listener should not be null", listener);
        assertTrue("Listener should be an instance of RemoteReceiverServerListener",
                listener instanceof AbstractServerSocketAppender.RemoteReceiverServerListener);

        // Additionally verify that the listener holds the same ServerSocket instance
        // (the inner class stores it in a private field named 'socket')
        // We use reflection because the field is private.
        try {
            java.lang.reflect.Field socketField = listener.getClass()
                    .getDeclaredField("socket");
            socketField.setAccessible(true);
            Object storedSocket = socketField.get(listener);
            assertThat("Stored socket should be the one supplied", storedSocket, sameInstance(mockSocket));
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to verify internal socket field: " + e.getMessage());
        }
    }
}
