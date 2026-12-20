package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.classic.encoder.PatternLayoutEncoder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.net.ServerSocket;
import java.lang.reflect.Field;

/**
 * Tests the protected {@code createServerListener(ServerSocket)} method of
 * {@link AbstractServerSocketAppender}. The test verifies that the method returns
 * an instance of the expected inner class {@code RemoteReceiverServerListener}
 * and that the listener holds the same {@link ServerSocket} that was supplied.
 */
public class AbstractServerSocketAppender_createServerListener_2_SBTest {

    @Test
    public void testCreateServerListener() throws Exception {
        // Arrange: create a real ServerSocket bound to an ephemeral port.
        ServerSocket serverSocket = new ServerSocket(0);
        try {
            // Create a concrete (anonymous) subclass of the abstract class.
            AbstractServerSocketAppender<Object> appender = new AbstractServerSocketAppender<Object>() {
                // The only abstract method in AbstractServerSocketAppender is getPST().
                // For the purpose of this test we can safely return null.
                @Override
                public PatternLayoutEncoder getPST() {
                    return null;
                }
            };

            // Act: invoke the protected method (accessible because the test is in the same package).
            ServerListener<?> listener = appender.createServerListener(serverSocket);

            // Assert: listener is not null.
            assertNotNull("Listener should not be null", listener);

            // Assert: the concrete class name should be RemoteReceiverServerListener.
            String simpleName = listener.getClass().getSimpleName();
            assertThat("Listener should be an instance of RemoteReceiverServerListener",
                    simpleName, Matchers.equalTo("RemoteReceiverServerListener"));

            // Assert: the listener stores the same ServerSocket instance that we passed.
            Field socketField = listener.getClass().getDeclaredField("socket");
            socketField.setAccessible(true);
            Object storedSocket = socketField.get(listener);
            assertSame("Listener must hold the same ServerSocket instance", serverSocket, storedSocket);
        } finally {
            // Clean up the socket.
            serverSocket.close();
        }
    }
}
