package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.concurrent.BlockingDeque;

import static org.junit.Assert.*;

public class AbstractSocketAppender_setQueueSize_13_SDTest {

    @Test
    public void testSetQueueSize() throws Exception {
        // Create a partial mock that calls real methods for AbstractSocketAppender
        @SuppressWarnings("unchecked")
        AbstractSocketAppender<Object> appender = (AbstractSocketAppender<Object>) Mockito.mock(
                AbstractSocketAppender.class,
                Mockito.CALLS_REAL_METHODS);

        // --------------------------------------------------------------------
        // 1. Setting queueSize to 0 should result in a null internal queue.
        // --------------------------------------------------------------------
        appender.setQueueSize(0);

        Field queueSizeField = AbstractSocketAppender.class.getDeclaredField("queueSize");
        queueSizeField.setAccessible(true);
        assertEquals("queueSize field should be 0 after setting to 0", 0, queueSizeField.getInt(appender));

        Field eventQueueField = AbstractSocketAppender.class.getDeclaredField("eventQueue");
        eventQueueField.setAccessible(true);
        assertNull("eventQueue should be null when queueSize is 0", eventQueueField.get(appender));

        // --------------------------------------------------------------------
        // 2. Setting a positive queueSize should create a bounded queue of that size.
        // --------------------------------------------------------------------
        int desiredSize = 7;
        appender.setQueueSize(desiredSize);

        assertEquals("queueSize field should reflect the value set",
                desiredSize, queueSizeField.getInt(appender));

        @SuppressWarnings("unchecked")
        BlockingDeque<Object> queue = (BlockingDeque<Object>) eventQueueField.get(appender);
        assertNotNull("eventQueue should be instantiated when queueSize > 0", queue);
        // The remaining capacity of a freshly created LinkedBlockingDeque equals its bound.
        assertEquals("eventQueue should have the configured capacity",
                desiredSize, queue.remainingCapacity());
    }
}
