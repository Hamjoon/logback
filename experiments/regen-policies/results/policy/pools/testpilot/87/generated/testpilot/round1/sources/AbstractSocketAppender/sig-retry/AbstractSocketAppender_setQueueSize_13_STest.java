package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.io.PrintStream;

/**
 * Tests for {@link AbstractSocketAppender#setQueueSize(int)}.
 */
public class AbstractSocketAppender_setQueueSize_13_STest {

    /**
     * A minimal concrete implementation of {@link AbstractSocketAppender}
     * that avoids any real network activity.
     */
    private static class TestSocketAppender<E> extends AbstractSocketAppender<E> {

        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 0;
        }

        @Override
        public java.net.InetAddress getRemoteAddress() {
            return null;
        }

        @Override
        public int getRemotePort() {
            return 0;
        }

        @Override
        public java.net.SocketAddress getRemoteSocketAddress() {
            return null;
        }

        @Override
        protected java.io.OutputStream getOutputStream() {
            return null;
        }

        @Override
        protected void startInternal() {
            // No real socket is opened – we only need the object to be start‑able.
        }

        @Override
        protected void stopInternal() {
            // Nothing to clean up.
        }

        // In some Logback versions getPST() is abstract.
        @Override
        protected PrintStream getPST() {
            return null;
        }
    }

    @Test
    public void testSetQueueSize() throws Exception {
        TestSocketAppender<Object> appender = new TestSocketAppender<>();

        // Access the private 'queueSize' field via reflection.
        Field queueSizeField = AbstractSocketAppender.class.getDeclaredField("queueSize");
        queueSizeField.setAccessible(true);

        // Verify the default value (as defined in Logback source – 256).
        int defaultQueueSize = (int) queueSizeField.get(appender);
        assertEquals("Default queueSize should be 256", 256, defaultQueueSize);

        // Change the queue size.
        int newSize = 42;
        appender.setQueueSize(newSize);

        // Verify that the field has been updated.
        int updatedQueueSize = (int) queueSizeField.get(appender);
        assertEquals("queueSize should be updated to the value passed to setQueueSize", newSize, updatedQueueSize);
    }
}
