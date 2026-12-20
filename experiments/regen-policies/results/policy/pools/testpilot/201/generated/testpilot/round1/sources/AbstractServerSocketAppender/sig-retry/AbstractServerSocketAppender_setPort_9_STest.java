package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import javax.net.ServerSocketFactory;
import java.lang.reflect.Field;
import java.net.ServerSocket;

/**
 * Test for {@link AbstractServerSocketAppender#setPort(int)}.
 */
public class AbstractServerSocketAppender_setPort_9_STest {

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * required to instantiate the abstract class.
     */
    private static class DummyAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op – we only need a concrete class for testing the setter.
        }

        @Override
        protected ServerSocketFactory getServerSocketFactory() {
            // Return the default factory; the actual socket is never created in this test.
            return ServerSocketFactory.getDefault();
        }

        /**
         * The abstract {@code getPST()} method (returning the server socket) must be
         * implemented even though it is not used in this test. Returning {@code null}
         * is sufficient because the test never starts the server.
         */
        @Override
        protected ServerSocket getPST() {
            return null;
        }
    }

    @Test
    public void testSetPort() throws Exception {
        DummyAppender appender = new DummyAppender();

        // Choose an arbitrary, valid port number.
        int expectedPort = 12345;

        // Invoke the method under test.
        appender.setPort(expectedPort);

        // Verify that the private field 'port' now holds the expected value.
        Field portField = AbstractServerSocketAppender.class.getDeclaredField("port");
        portField.setAccessible(true);
        int actualPort = (int) portField.get(appender);

        assertEquals("Port should be set to the value passed to setPort()", expectedPort, actualPort);
    }
}
