package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.PostProcessor;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_getQueueSize_14_SBDTest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender}
     * required for instantiation in the test.
     */
    private static class DummySocketAppender extends AbstractSocketAppender<Object> {

        /**
         * The {@code AbstractSocketAppender} requires a concrete implementation of
         * {@link #getPST()}. For the purpose of this test we can safely return
         * {@code null} because the queue‑size logic does not depend on the
         * post‑processor.
         */
        @Override
        protected PostProcessor<Object> getPST() {
            return null;
        }
    }

    @Test
    public void testGetQueueSize() {
        DummySocketAppender appender = new DummySocketAppender();

        // Verify the default queue size defined by Logback (256)
        int defaultQueueSize = appender.getQueueSize();
        assertEquals("Default queue size should be 256", 256, defaultQueueSize);

        // Change the queue size and verify the getter reflects the new value
        int newSize = 1234;
        appender.setQueueSize(newSize);
        assertEquals("Queue size should reflect the value set via setQueueSize()", newSize, appender.getQueueSize());
    }
}
