package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Test for {@link AbstractSocketAppender#getQueueSize()}.
 */
public class AbstractSocketAppender_getQueueSize_14_STest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender}
     * required for instantiating the abstract class.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        /**
         * Returns the protocol string required by {@link AbstractSocketAppender}.
         * The concrete value is irrelevant for the queue‑size test.
         */
        @Override
        public String getPST() {
            return "TCP";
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
