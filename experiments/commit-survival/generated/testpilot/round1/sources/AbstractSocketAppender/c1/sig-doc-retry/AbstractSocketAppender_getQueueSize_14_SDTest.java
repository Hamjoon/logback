package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.encoder.Encoder;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_getQueueSize_14_SDTest {

    /**
     * Concrete subclass of {@link AbstractSocketAppender} used only for testing.
     * The abstract {@code getPST()} method is implemented with a stub returning {@code null}
     * because the test does not depend on its behaviour.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op: we are only interested in the queueSize property.
        }

        @Override
        protected Encoder<Object> getPST() {
            // Stub implementation – not used in this test.
            return null;
        }
    }

    @Test
    public void testGetQueueSize() {
        // Create the test appender
        TestSocketAppender appender = new TestSocketAppender();

        // Capture the default queue size (the implementation defines a default, e.g. 256)
        int defaultSize = appender.getQueueSize();

        // Choose a different size to set – ensure it differs from the default
        int newSize = defaultSize == Integer.MAX_VALUE ? defaultSize - 1 : defaultSize + 1;

        // Set the new queue size
        appender.setQueueSize(newSize);

        // Verify that the getter returns the value we just set
        assertEquals(
                "getQueueSize() should return the value set via setQueueSize()",
                newSize,
                appender.getQueueSize()
        );
    }
}
