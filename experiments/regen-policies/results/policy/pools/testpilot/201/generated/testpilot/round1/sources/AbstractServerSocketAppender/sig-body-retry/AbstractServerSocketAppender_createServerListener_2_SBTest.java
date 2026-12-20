package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.encoder.PatternLayoutEncoder;
import org.junit.Test;
import org.mockito.Mockito;

import javax.net.ServerSocketFactory;
import java.lang.reflect.Field;
import java.net.ServerSocket;

import static org.junit.Assert.*;

public class AbstractServerSocketAppender_createServerListener_2_SBTest {

    /**
     * Minimal concrete subclass of {@link AbstractServerSocketAppender} that implements
     * the remaining abstract methods.  The implementations are no‑ops because the
     * test only exercises {@link AbstractServerSocketAppender#createServerListener(ServerSocket)}.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected ServerSocketFactory getServerSocketFactory() {
            // Not needed for this test.
            return null;
        }

        @Override
        public void start() {
            // No‑op.
        }

        @Override
        public void stop() {
            // No‑op.
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op.
        }

        /**
         * The original abstract class declares {@code getPST()} (PatternLayoutEncoder) as
         * abstract.  For the purpose of this test we can safely return {@code null}
         * because the method is never invoked.
         */
        @Override
        protected PatternLayoutEncoder getPST() {
            return null;
        }
    }

    @Test
    public void testCreateServerListener() throws Exception {
        // Arrange
        TestAppender appender = new TestAppender();
        ServerSocket mockSocket = Mockito.mock(ServerSocket.class);

        // Act
        ServerListener<?> listener = appender.createServerListener(mockSocket);

        // Assert – listener is created
        assertNotNull("Listener should not be null", listener);

        // Assert – the concrete class created by the appender is the expected one.
        // The inner class is package‑private, therefore we compare by simple name.
        assertEquals("RemoteReceiverServerListener",
                listener.getClass().getSimpleName());

        // Assert – the listener holds the same ServerSocket instance that we passed
        Field socketField = listener.getClass().getDeclaredField("socket");
        socketField.setAccessible(true);
        Object socketInListener = socketField.get(listener);
        assertSame("The ServerSocket stored in the listener must be the one supplied",
                mockSocket, socketInListener);
    }
}
