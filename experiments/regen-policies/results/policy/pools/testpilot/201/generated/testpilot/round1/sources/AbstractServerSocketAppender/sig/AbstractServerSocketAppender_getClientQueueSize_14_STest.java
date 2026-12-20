package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.AbstractSocketAppender;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;
import static org.junit.Assert.*;

import java.net.InetAddress;
import java.net.SocketAddress;

/**
 * Tests for {@link AbstractServerSocketAppender#getClientQueueSize()}.
 */
public class AbstractServerSocketAppender_getClientQueueSize_14_STest {

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * that provides no‑op server handling. This allows us to instantiate the
     * abstract class and exercise its concrete methods.
     */
    private static class TestAppender<E> extends AbstractServerSocketAppender<E> {

        @Override
        protected void startServer() {
            // no‑op
        }

        @Override
        protected void stopServer() {
            // no‑op
        }

        @Override
        public int getServerPort() {
            return 0;
        }

        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getRemotePort() {
            return 0;
        }

        @Override
        public InetAddress getRemoteAddress() {
            return null;
        }

        @Override
        public SocketAddress getRemoteSocketAddress() {
            return null;
        }

        @Override
        public String getRemoteHostName() {
            return "localhost";
        }

        @Override
        protected void append(E eventObject) {
            // no‑op – not needed for this test
        }

        @Override
        public void start() {
            // no‑op – avoid starting a real server
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        public PreSerializationTransformer<E> getPreSerializationTransformer() {
            return null;
        }
    }

    @Test
    public void testGetClientQueueSize() {
        // Arrange: create a concrete instance of the abstract class
        TestAppender<Object> appender = new TestAppender<>();

        // Act & Assert: default value should be the constant defined in the class (256)
        assertEquals("Default client queue size should be 256", 256, appender.getClientQueueSize());

        // Change the queue size via the public setter
        appender.setClientQueueSize(42);

        // Verify that the getter reflects the new value
        assertEquals("Client queue size should reflect the value set via setter", 42, appender.getClientQueueSize());
    }
}
