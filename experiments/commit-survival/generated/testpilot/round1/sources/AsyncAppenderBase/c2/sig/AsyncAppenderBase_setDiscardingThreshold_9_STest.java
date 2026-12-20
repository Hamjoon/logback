package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link AsyncAppenderBase#setDiscardingThreshold(int)}.
 */
public class AsyncAppenderBase_setDiscardingThreshold_9_STest {

    /**
     * Simple concrete subclass of {@link AsyncAppenderBase} so that we can
     * instantiate it and exercise the {@code setDiscardingThreshold} method.
     */
    private static class DummyAsyncAppender extends AsyncAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: we are only interested in the discarding‑threshold behaviour.
        }
    }

    @Test
    public void testSetDiscardingThreshold() {
        DummyAsyncAppender appender = new DummyAsyncAppender();

        // The default threshold should be Integer.MAX_VALUE (as defined in the source).
        assertEquals("Default discarding threshold should be Integer.MAX_VALUE",
                Integer.MAX_VALUE, appender.getDiscardingThreshold());

        // Set a custom threshold and verify that the getter reflects the new value.
        int newThreshold = 123;
        appender.setDiscardingThreshold(newThreshold);
        assertEquals("Discarding threshold should be updated to the value passed to setDiscardingThreshold",
                newThreshold, appender.getDiscardingThreshold());

        // Setting another value (including a negative one) should also be reflected.
        int anotherThreshold = -1;
        appender.setDiscardingThreshold(anotherThreshold);
        assertEquals("Discarding threshold should accept and return negative values as set",
                anotherThreshold, appender.getDiscardingThreshold());
    }
}
