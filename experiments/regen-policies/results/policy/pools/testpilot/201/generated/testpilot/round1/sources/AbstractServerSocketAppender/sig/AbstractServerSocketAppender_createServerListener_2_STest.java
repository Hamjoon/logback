package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import java.net.ServerSocket;
import java.lang.reflect.Method;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class AbstractServerSocketAppender_createServerListener_2_STest {

    // Minimal concrete subclass to be able to instantiate the abstract class
    private static class TestServerSocketAppender extends AbstractServerSocketAppender<Object> {
        @Override
        protected Object buildEvent(Object msg) {
            // simply return the message as the event
            return msg;
        }

        @Override
        protected void append(Object eventObject) {
            // no‑op for the test
        }
    }

    @Test
    public void testCreateServerListener() throws Exception {
        // Arrange: create the appender and a ServerSocket bound to an arbitrary free port
        TestServerSocketAppender appender = new TestServerSocketAppender();
        ServerSocket serverSocket = new ServerSocket(0); // OS chooses a free port

        // Act: invoke the protected createServerListener method via reflection
        Method createMethod = AbstractServerSocketAppender.class
                .getDeclaredMethod("createServerListener", ServerSocket.class);
        createMethod.setAccessible(true);
        Object listener = createMethod.invoke(appender, serverSocket);

        // Assert: a non‑null listener of the expected inner type is returned
        assertNotNull("Listener should not be null", listener);
        assertTrue("Listener should be an instance of AbstractServerSocketAppender.ServerListener",
                listener instanceof AbstractServerSocketAppender.ServerListener);

        // Verify that the listener holds the same ServerSocket instance that we passed in
        Field socketField = listener.getClass().getDeclaredField("socket");
        socketField.setAccessible(true);
        Object socketInListener = socketField.get(listener);
        assertSame("Listener should contain the same ServerSocket instance", serverSocket, socketInListener);

        // Clean up
        serverSocket.close();
    }
}
