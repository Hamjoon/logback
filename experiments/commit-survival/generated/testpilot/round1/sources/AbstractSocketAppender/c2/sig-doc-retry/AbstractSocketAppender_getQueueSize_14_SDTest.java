package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Fixed test class for {@link AbstractSocketAppender#getQueueSize()}.
 * The concrete {@code TestSocketAppender} now implements all abstract methods,
 * including the previously missing {@code getPST()} method.
 */
public class AbstractSocketAppender_getQueueSize_14_SDTest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender} so that we can
     * instantiate it and exercise {@code getQueueSize()}.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        // AbstractSocketAppender requires these three methods.
        @Override
        public String getRemoteHost() {
            return null;
        }

        @Override
        public int getPort() {
            return 0;
        }

        @Override
        public java.net.InetAddress getRemoteAddress() {
            return null;
        }

        // The missing abstract method – returning {@code null} is sufficient for the test.
        @Override
        public PST getPST() {
            return null;
        }
    }

    @Test
    public void testGetQueueSize() {
        TestSocketAppender appender = new TestSocketAppender();

        // The default queue size defined in AbstractSocketAppender is 256.
        assertEquals("Default queue size should be 256", 256, appender.getQueueSize());

        // Change the queue size and verify the getter reflects the new value.
        int newSize = 123;
        appender.setQueueSize(newSize);
        assertEquals("Queue size should reflect the value set via setQueueSize()", newSize,
                appender.getQueueSize());
    }
}
