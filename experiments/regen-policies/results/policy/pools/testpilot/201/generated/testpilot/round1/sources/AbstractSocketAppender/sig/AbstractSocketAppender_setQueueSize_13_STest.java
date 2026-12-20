package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link AbstractSocketAppender#setQueueSize(int)}.
 */
public class AbstractSocketAppender_setQueueSize_13_STest {

    @Test
    public void testSetQueueSize() throws Exception {
        // Create a partial mock that calls real methods (so we can invoke setQueueSize)
        @SuppressWarnings("unchecked")
        AbstractSocketAppender<Object> appender =
                (AbstractSocketAppender<Object>) Mockito.mock(AbstractSocketAppender.class, Mockito.CALLS_REAL_METHODS);

        // Choose a new queue size different from the default (default is 256 in Logback)
        int newQueueSize = 123;

        // Invoke the method under test
        appender.setQueueSize(newQueueSize);

        // Use reflection to read the private 'queueSize' field
        Field queueSizeField = AbstractSocketAppender.class.getDeclaredField("queueSize");
        queueSizeField.setAccessible(true);
        int actualQueueSize = (int) queueSizeField.get(appender);

        // Verify that the field was updated correctly
        assertEquals("queueSize should be updated by setQueueSize()", newQueueSize, actualQueueSize);
    }
}
