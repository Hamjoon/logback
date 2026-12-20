package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.net.InetAddress;

/**
 * Test for {@link AbstractSocketAppender#getQueueSize()}.
 */
public class AbstractSocketAppender_getQueueSize_14_STest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender}
     * required for instantiating the abstract class.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 0;
        }

        @Override
        public InetAddress getRemoteAddress() {
            return null;
        }

        @Override
        public int getRemotePort() {
            return 0;
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op: we are only interested in the queue‑size behaviour.
        }
    }

    @Test
    public void testGetQueueSize() {
        TestSocketAppender appender = new TestSocketAppender();

        // Verify the default queue size (the implementation defines it as 0).
        int defaultSize = appender.getQueueSize();
        assertEquals("Default queue size should be 0", 0, defaultSize);

        // Change the queue size via the public setter and verify the getter reflects it.
        int newSize = 42;
        appender.setQueueSize(newSize);
        assertEquals("Queue size should reflect the value set via setQueueSize()", newSize, appender.getQueueSize());

        // Ensure the value really changed from the default.
        assertNotEquals("Queue size after setting should differ from the default", defaultSize, appender.getQueueSize());
    }
}
