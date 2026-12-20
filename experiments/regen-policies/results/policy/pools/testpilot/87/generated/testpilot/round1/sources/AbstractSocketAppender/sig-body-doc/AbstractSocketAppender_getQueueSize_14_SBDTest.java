package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_getQueueSize_14_SBDTest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender}
     * required for testing the {@code getQueueSize()} method.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        @Override
        protected String getRemoteHost() {
            // Dummy host – not used in this test
            return "localhost";
        }

        @Override
        protected int getRemotePort() {
            // Dummy port – not used in this test
            return 0;
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op: we are not testing actual logging behaviour
        }
    }

    @Test
    public void testGetQueueSize() {
        TestSocketAppender appender = new TestSocketAppender();

        // Set a known queue size and verify that the getter returns the same value.
        int expectedQueueSize = 42;
        appender.setQueueSize(expectedQueueSize);

        assertEquals("The queue size returned by getQueueSize() should match the value set via setQueueSize().",
                     expectedQueueSize, appender.getQueueSize());
    }
}
