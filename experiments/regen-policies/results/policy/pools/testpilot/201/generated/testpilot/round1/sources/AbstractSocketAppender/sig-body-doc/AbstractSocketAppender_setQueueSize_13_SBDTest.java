package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class AbstractSocketAppender_setQueueSize_13_SBDTest {

    @Test
    public void testSetQueueSize() throws Exception {
        // Create a real‑method mock of the abstract class so that concrete methods (including setQueueSize)
        // are executed while abstract methods are left as no‑ops.
        @SuppressWarnings("unchecked")
        AbstractSocketAppender<Object> appender = (AbstractSocketAppender<Object>) Mockito.mock(
                AbstractSocketAppender.class,
                Mockito.CALLS_REAL_METHODS);

        // Verify the default value (logback's default is 0)
        Field queueSizeField = AbstractSocketAppender.class.getDeclaredField("queueSize");
        queueSizeField.setAccessible(true);
        int defaultQueueSize = (int) queueSizeField.get(appender);
        assertEquals("Default queueSize should be 0", 0, defaultQueueSize);

        // Set a new queue size and verify that the private field is updated accordingly
        int newSize = 42;
        appender.setQueueSize(newSize);
        int actualQueueSize = (int) queueSizeField.get(appender);
        assertEquals("queueSize should be updated to the value passed to setQueueSize", newSize, actualQueueSize);
    }
}
