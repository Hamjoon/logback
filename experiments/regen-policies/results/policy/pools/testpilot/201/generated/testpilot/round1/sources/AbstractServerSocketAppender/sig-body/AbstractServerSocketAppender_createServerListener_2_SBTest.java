package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import org.mockito.Mockito;

import javax.net.ServerSocketFactory;
import java.lang.reflect.Field;
import java.net.ServerSocket;

import static org.junit.Assert.*;

public class AbstractServerSocketAppender_createServerListener_2_SBTest {

    // Minimal concrete subclass so we can instantiate the abstract class.
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected ServerSocketFactory getServerSocketFactory() {
            // Not used in this test.
            return null;
        }

        @Override
        public void start() {
            // No‑op for the test.
        }

        @Override
        public void stop() {
            // No‑op for the test.
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op for the test.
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

        // Assert – correct concrete type
        assertTrue("Listener should be an instance of RemoteReceiverServerListener",
                listener instanceof AbstractServerSocketAppender.RemoteReceiverServerListener);

        // Assert – the listener holds the same ServerSocket instance that we passed
        Field socketField = listener.getClass().getDeclaredField("socket");
        socketField.setAccessible(true);
        Object socketInListener = socketField.get(listener);
        assertSame("The ServerSocket stored in the listener must be the one supplied",
                mockSocket, socketInListener);
    }
}
