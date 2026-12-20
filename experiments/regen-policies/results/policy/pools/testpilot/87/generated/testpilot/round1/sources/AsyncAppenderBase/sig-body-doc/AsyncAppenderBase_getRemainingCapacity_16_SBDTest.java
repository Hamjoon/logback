package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.spi.AppenderAttachableImpl;
import org.junit.Test;
import static org.junit.Assert.*;

public class AsyncAppenderBase_getRemainingCapacity_16_SBDTest {

    /**
     * Minimal concrete implementation of {@link AsyncAppenderBase} that simply
     * discards the events it receives. This allows us to exercise the queue
     * handling logic (including {@code getRemainingCapacity()}) without needing
     * any real downstream appenders.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<Object> {
        // Use the default AppenderAttachable implementation
        private final AppenderAttachableImpl<Object> aai = new AppenderAttachableImpl<>();

        @Override
        protected void append(Object eventObject) {
            // No‑op: we are only interested in the queue behaviour.
        }

        @Override
        public AppenderAttachableImpl<Object> getAppenderAttachableImpl() {
            return aai;
        }
    }

    @Test
    public void testGetRemainingCapacity() {
        // Create a concrete async appender with a tiny queue so the test is fast.
        TestAsyncAppender appender = new TestAsyncAppender();
        appender.setQueueSize(5);          // total capacity = 5
        appender.start();                  // creates the internal BlockingQueue

        try {
            // Initially the queue is empty, so remaining capacity should equal the size.
            assertEquals(5, appender.getRemainingCapacity());

            // Enqueue three events.
            appender.doAppend(new Object());
            appender.doAppend(new Object());
            appender.doAppend(new Object());

            // After three puts, 2 slots should be free.
            assertEquals(2, appender.getRemainingCapacity());

            // Fill the queue completely.
            appender.doAppend(new Object());
            appender.doAppend(new Object());

            // Queue is now full – remaining capacity must be zero.
            assertEquals(0, appender.getRemainingCapacity());
        } finally {
            // Ensure the background thread is terminated even if an assertion fails.
            appender.stop();
        }
    }
}
