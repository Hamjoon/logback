package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.ServerSocket;

import static org.junit.Assert.*;

public class AbstractServerSocketAppender_createServerListener_2_STest {

    /**
     * Minimal concrete subclass of {@link AbstractServerSocketAppender} that satisfies the
     * abstract contract.  The {@code getPST()} method is required by the superclass – the
     * concrete return type is not relevant for this test, therefore we simply return {@code null}.
     */
    private static class TestServerSocketAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected Object buildEvent(Object msg) {
            // For the purpose of the test we just return the message unchanged.
            return msg;
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op – we are not testing the actual appending behaviour.
        }

        /**
         * The abstract {@code getPST()} method in {@code AbstractServerSocketAppender}
         * (PST = Pattern‑selector‑type).  The concrete type is not needed for the
         * {@code createServerListener} test, so we return {@code null}.
         */
        @Override
        public Object getPST() {
            return null;
        }
    }

    @Test
    public void testCreateServerListener() throws Exception {
        // -----------------------------------------------------------------
        // Arrange
        // -----------------------------------------------------------------
        TestServerSocketAppender appender = new TestServerSocketAppender();
        ServerSocket serverSocket = new ServerSocket(0); // let OS pick a free port

        // -----------------------------------------------------------------
        // Act – invoke the protected createServerListener method via reflection
        // -----------------------------------------------------------------
        Method createMethod = AbstractServerSocketAppender.class
                .getDeclaredMethod("createServerListener", ServerSocket.class);
        createMethod.setAccessible(true);
        Object listener = createMethod.invoke(appender, serverSocket);

        // -----------------------------------------------------------------
        // Assert – basic sanity checks
        // -----------------------------------------------------------------
        assertNotNull("Listener should not be null", listener);

        // The inner class is package‑private (or private), therefore we obtain it
        // via its binary name.
        Class<?> serverListenerClass = Class.forName(
                "ch.qos.logback.core.net.server.AbstractServerSocketAppender$ServerListener");

        assertTrue("Listener should be an instance of AbstractServerSocketAppender.ServerListener",
                serverListenerClass.isInstance(listener));

        // Verify that the listener holds the same ServerSocket instance that we passed in
        Field socketField = listener.getClass().getDeclaredField("socket");
        socketField.setAccessible(true);
        Object socketInListener = socketField.get(listener);
        assertSame("Listener should contain the same ServerSocket instance",
                serverSocket, socketInListener);

        // -----------------------------------------------------------------
        // Clean‑up
        // -----------------------------------------------------------------
        serverSocket.close();
    }
}
