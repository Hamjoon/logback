package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_getQueueSize_14_SDTest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender} used for testing.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op: we are only interested in the queueSize property.
        }

        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getRemotePort() {
            return 0;
        }

        /**
         * The abstract {@code getPST()} method required by {@link AbstractSocketAppender}.
         * The concrete return type is not relevant for this test, so we simply return {@code null}.
         */
        @Override
        public String getPST() {
            return null;
        }
    }

    @Test
    public void testGetQueueSize() {
        TestSocketAppender appender = new TestSocketAppender();

        // Verify the default queue size defined in AbstractSocketAppender (256)
        assertEquals("Default queue size should be 256", 256, appender.getQueueSize());

        // Change the queue size and verify the getter reflects the new value
        appender.setQueueSize(42);
        assertEquals("Queue size after setter should be 42", 42, appender.getQueueSize());
    }
}
