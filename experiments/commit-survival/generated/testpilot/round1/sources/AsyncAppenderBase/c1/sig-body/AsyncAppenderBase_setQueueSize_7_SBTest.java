package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.spi.AppenderAttachableImpl;
import ch.qos.logback.core.util.InterruptUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Test for {@link AsyncAppenderBase#setQueueSize(int)}.
 */
public class AsyncAppenderBase_setQueueSize_7_SBTest {

    /**
     * Minimal concrete subclass that exposes the protected {@code queueSize}
     * field via a public getter.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<Object> {
        public int getQueueSize() {
            return this.queueSize;
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op: we are only interested in the queueSize handling.
        }
    }

    @Test
    public void testSetQueueSize() {
        TestAsyncAppender appender = new TestAsyncAppender();

        // Capture the default size (Logback defaults to 256, but we don't rely on that value)
        int defaultSize = appender.getQueueSize();

        // Choose a new size that is different from the default
        int newSize = defaultSize + 123;

        // Apply the new size
        appender.setQueueSize(newSize);

        // Verify that the internal field was updated
        assertEquals("Queue size should be updated by setQueueSize()", newSize, appender.getQueueSize());
    }
}
