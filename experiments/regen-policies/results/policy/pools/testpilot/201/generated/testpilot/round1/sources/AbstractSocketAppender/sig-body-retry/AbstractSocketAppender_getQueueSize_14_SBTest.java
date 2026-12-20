package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_getQueueSize_14_SBTest {

    @Test
    public void testGetQueueSize() {
        // Create a minimal concrete subclass of the abstract class.
        AbstractSocketAppender<Object> appender = new AbstractSocketAppender<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op: we are only interested in the queueSize handling.
            }

            // AbstractSocketAppender defines an abstract method getPST().
            // For the purpose of this test we can simply return null.
            @Override
            protected AbstractSocketAppender.PostProcessor<Object> getPST() {
                return null;
            }
        };

        // Verify the default value (usually 0) before any configuration.
        int defaultQueueSize = appender.getQueueSize();
        assertEquals(0, defaultQueueSize);

        // Set a custom queue size and verify that the getter returns it.
        int expectedQueueSize = 123;
        appender.setQueueSize(expectedQueueSize);
        assertEquals(expectedQueueSize, appender.getQueueSize());
    }
}
