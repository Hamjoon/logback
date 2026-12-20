package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Test for {@link AsyncAppenderBase#setQueueSize(int)}.
 */
public class AsyncAppenderBase_setQueueSize_8_SBTest {

    /**
     * Minimal concrete implementation of {@link AsyncAppenderBase} so that we can
     * instantiate it and inspect the internal {@code queueSize} field via reflection.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<String> {
        @Override
        protected void append(String eventObject) {
            // No‑op for testing purposes.
        }
    }

    @Test
    public void testSetQueueSize() throws Exception {
        TestAsyncAppender appender = new TestAsyncAppender();

        // First set a positive queue size and verify the internal field.
        appender.setQueueSize(500);
        Field queueSizeField = AsyncAppenderBase.class.getDeclaredField("queueSize");
        queueSizeField.setAccessible(true);
        int actualSize = (int) queueSizeField.get(appender);
        assertEquals("queueSize should be set to 500", 500, actualSize);

        // Then set it to zero (allowed by the setter) and verify again.
        appender.setQueueSize(0);
        int actualZeroSize = (int) queueSizeField.get(appender);
        assertEquals("queueSize should be set to 0", 0, actualZeroSize);
    }
}
