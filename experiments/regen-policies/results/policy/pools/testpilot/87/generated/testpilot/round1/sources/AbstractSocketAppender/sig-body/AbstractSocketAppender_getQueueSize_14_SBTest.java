package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AbstractSocketAppender#getQueueSize()}.
 */
public class AbstractSocketAppender_getQueueSize_14_SBTest {

    @Test
    public void testGetQueueSize() {
        // Create a partial mock of the abstract class that calls real methods.
        @SuppressWarnings("unchecked")
        AbstractSocketAppender<Object> appender = (AbstractSocketAppender<Object>)
                Mockito.mock(AbstractSocketAppender.class, Mockito.CALLS_REAL_METHODS);

        // Verify the default value (implementation‑specific, usually 0)
        int defaultSize = appender.getQueueSize();
        assertTrue("Default queue size should be non‑negative", defaultSize >= 0);

        // Set a custom queue size and verify that the getter returns it.
        int expectedSize = 123;
        appender.setQueueSize(expectedSize);
        assertEquals("getQueueSize() should return the value set via setQueueSize()", 
                     expectedSize, appender.getQueueSize());
    }
}
