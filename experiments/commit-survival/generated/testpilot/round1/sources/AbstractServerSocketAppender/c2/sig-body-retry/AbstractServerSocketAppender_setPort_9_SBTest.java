package ch.qos.logback.core.net.server;

import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/**
 * Test for {@link AbstractServerSocketAppender#setPort(int)}.
 */
public class AbstractServerSocketAppender_setPort_9_SBTest {

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * that allows us to instantiate the abstract class and inspect the
     * {@code port} field after invoking {@code setPort(int)}.
     */
    private static class ConcreteServerSocketAppender<E> extends AbstractServerSocketAppender<E> {

        @Override
        protected void startServer() {
            // No‑op for testing
        }

        @Override
        protected void stopServer() {
            // No‑op for testing
        }

        @Override
        protected String getRemoteHost() {
            return null;
        }

        @Override
        protected int getRemotePort() {
            return 0;
        }

        @Override
        protected java.net.InetAddress getRemoteAddress() {
            return null;
        }

        @Override
        protected java.net.SocketAddress getRemoteSocketAddress() {
            return null;
        }

        @Override
        protected String getRemoteHostName() {
            return null;
        }

        @Override
        protected PreSerializationTransformer<E> getPST() {
            // No‑op transformer for testing
            return null;
        }
    }

    @Test
    public void testSetPort() throws Exception {
        ConcreteServerSocketAppender<Object> appender = new ConcreteServerSocketAppender<>();

        // Choose an arbitrary, non‑negative port number for testing.
        int expectedPort = 12345;
        appender.setPort(expectedPort);

        // Use reflection to access the protected 'port' field defined in AbstractServerSocketAppender.
        Field portField = AbstractServerSocketAppender.class.getDeclaredField("port");
        portField.setAccessible(true);
        int actualPort = (int) portField.get(appender);

        assertEquals("Port should be set to the value passed to setPort()", expectedPort, actualPort);
    }
}
