package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.concurrent.BlockingDeque;

import static org.junit.Assert.*;

public class AbstractSocketAppender_setQueueSize_13_SDTest {

    /**
     * Helper that returns the {@link BlockingDeque} field declared in {@link AbstractSocketAppender}.
     * The actual field name may differ between Logback versions (e.g. {@code eventQueue},
     * {@code queue}, etc.). This method inspects the declared fields and returns the first
     * one whose type is assignable from {@link BlockingDeque}.
     */
    private static Field findBlockingDequeField() throws NoSuchFieldException {
        for (Field f : AbstractSocketAppender.class.getDeclaredFields()) {
            if (BlockingDeque.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                return f;
            }
        }
        throw new NoSuchFieldException("No BlockingDeque field found in AbstractSocketAppender");
    }

    @Test
    public void testSetQueueSize() throws Exception {
        // --------------------------------------------------------------------
        // Create a partial mock that calls real methods for AbstractSocketAppender
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        AbstractSocketAppender<Object> appender = (AbstractSocketAppender<Object>) Mockito.mock(
                AbstractSocketAppender.class,
                Mockito.CALLS_REAL_METHODS);

        // --------------------------------------------------------------------
        // 1. Setting queueSize to 0 should result in a null internal queue.
        // --------------------------------------------------------------------
        appender.setQueueSize(0);

        // Verify the primitive field 'queueSize' was updated.
        Field queueSizeField = AbstractSocketAppender.class.getDeclaredField("queueSize");
        queueSizeField.setAccessible(true);
        assertEquals("queueSize field should be 0 after setting to 0",
                0, queueSizeField.getInt(appender));

        // Verify that the internal queue reference is null.
        Field dequeField = findBlockingDequeField();
        assertNull("Internal BlockingDeque should be null when queueSize is 0",
                dequeField.get(appender));

        // --------------------------------------------------------------------
        // 2. Setting a positive queueSize should create a bounded queue of that size.
        // --------------------------------------------------------------------
        int desiredSize = 7;
        appender.setQueueSize(desiredSize);

        // The primitive field must now hold the new size.
        assertEquals("queueSize field should reflect the value set",
                desiredSize, queueSizeField.getInt(appender));

        // The internal queue must be instantiated and bounded.
        @SuppressWarnings("unchecked")
        BlockingDeque<Object> queue = (BlockingDeque<Object>) dequeField.get(appender);
        assertNotNull("Internal BlockingDeque should be instantiated when queueSize > 0", queue);
        // For a freshly created LinkedBlockingDeque the remaining capacity equals its bound.
        assertEquals("Internal BlockingDeque should have the configured capacity",
                desiredSize, queue.remainingCapacity());
    }
}
