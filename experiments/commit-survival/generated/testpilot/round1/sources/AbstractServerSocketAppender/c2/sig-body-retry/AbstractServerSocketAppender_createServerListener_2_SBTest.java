package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.ServerSocket;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

/**
 * Fixed test for {@link AbstractServerSocketAppender#createServerListener(java.net.ServerSocket)}.
 *
 * <p>The original test failed because:
 * <ul>
 *   <li>The generic type used ({@code Object}) does not satisfy the bound {@code T extends Client}.</li>
 *   <li>{@link AbstractServerSocketAppender} declares an additional abstract method {@code getPST()} that
 *       must be implemented.</li>
 *   <li>The inner class {@code RemoteReceiverServerListener} is a non‑static inner class, therefore it must be
 *       referenced via {@code AbstractServerSocketAppender.RemoteReceiverServerListener}.</li>
 * </ul>
 *
 * <p>This version supplies a concrete type that satisfies the generic bound
 * ({@link RemoteReceiverClient}), implements the missing {@code getPST()} method,
 * and adjusts the test code accordingly.
 */
public class AbstractServerSocketAppender_createServerListener_2_SBTest {

    /**
     * Concrete subclass that simply exposes the protected {@code createServerListener}
     * method for testing.
     */
    private static class TestAppender extends AbstractServerSocketAppender<RemoteReceiverClient> {

        /** Expose the protected method via a public wrapper. */
        public ServerListener<RemoteReceiverClient> exposeCreateServerListener(ServerSocket socket) {
            return super.createServerListener(socket);
        }

        /** Required abstract method – not used in this test, so we return {@code null}. */
        @Override
        protected RemoteReceiverClient createRemoteReceiverClient(java.net.Socket socket) {
            return null;
        }

        /**
         * Required abstract method introduced in newer Logback versions.
         * The method returns the pattern‑layout encoder used for formatting
         * incoming events. It is irrelevant for this unit test, therefore we
         * return {@code null}.
         */
        @Override
        protected ch.qos.logback.core.encoder.LayoutWrappingEncoder<?> getPST() {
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
        ServerListener<RemoteReceiverClient> listener = appender.exposeCreateServerListener(mockSocket);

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
