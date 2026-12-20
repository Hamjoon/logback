package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.ServerSocket;

import static org.junit.Assert.*;

public class AbstractServerSocketAppender_createServerListener_2_STest {

    // Minimal concrete subclass to be able to instantiate the abstract class
    private static class TestAppender extends AbstractServerSocketAppender<Object> {
        @Override
        protected RemoteReceiverClient createRemoteReceiverClient(java.net.Socket socket) {
            // Not needed for this test
            return null;
        }

        @Override
        public void start() {
            // No‑op
        }

        @Override
        public void stop() {
            // No‑op
        }
    }

    @Test
    public void testCreateServerListener() throws Exception {
        TestAppender appender = new TestAppender();

        // Obtain the protected method via reflection
        Method createListenerMethod = AbstractServerSocketAppender.class
                .getDeclaredMethod("createServerListener", ServerSocket.class);
        createListenerMethod.setAccessible(true);

        // Create a ServerSocket bound to an arbitrary free port
        try (ServerSocket serverSocket = new ServerSocket(0)) {
            // Invoke the method
            Object listener = createListenerMethod.invoke(appender, serverSocket);

            // Basic sanity checks
            assertNotNull("Listener should not be null", listener);
            assertTrue("Listener should be an instance of the inner ServerListener class",
                    listener.getClass().getSimpleName().contains("ServerListener"));

            // Verify that the listener holds the same ServerSocket instance
            Field socketField = listener.getClass().getDeclaredField("serverSocket");
            socketField.setAccessible(true);
            ServerSocket innerSocket = (ServerSocket) socketField.get(listener);
            assertSame("The ServerSocket inside the listener must be the one supplied",
                    serverSocket, innerSocket);
        }
    }
}
