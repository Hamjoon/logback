package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.ServerSocket;

import static org.junit.Assert.*;

public class AbstractServerSocketAppender_createServerListener_2_STest {

    /**
     * Minimal concrete subclass that satisfies all abstract contracts of
     * {@link AbstractServerSocketAppender}.  Only the methods required for the
     * test are implemented; the rest are no‑ops.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected RemoteReceiverClient createRemoteReceiverClient(java.net.Socket socket) {
            // Not needed for this test
            return null;
        }

        /**
         * The original abstract class defines an abstract {@code getPST()} method.
         * Its purpose is not relevant for the current test, so we simply return a
         * dummy value.  The return type in Logback is {@code int}, therefore we
         * match that signature.
         */
        @Override
        public int getPST() {
            return 0; // dummy port value
        }

        @Override
        public void start() {
            // No‑op – we do not start any server in this unit test
        }

        @Override
        public void stop() {
            // No‑op – we do not start any server in this unit test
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
