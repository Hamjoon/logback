package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code stop()} implementation of {@link AsyncAppenderBase}.
 */
public class AsyncAppenderBase_stop_4_SBTest {

    /**
     * Concrete implementation of {@link AsyncAppenderBase} that records
     * status messages instead of sending them to a {@link StatusManager}.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<Object> {
        String infoMsg;
        String warnMsg;
        String errorMsg;
        Throwable errorThrowable;

        @Override
        protected void append(Object eventObject) {
            // No‑op – we never actually log events in this test.
        }

        @Override
        public void addInfo(String msg) {
            this.infoMsg = msg;
        }

        @Override
        public void addWarn(String msg) {
            this.warnMsg = msg;
        }

        @Override
        public void addError(String msg, Throwable ex) {
            this.errorMsg = msg;
            this.errorThrowable = ex;
        }

        /** Expose the worker thread for assertions. */
        Thread getWorker() {
            return this.worker;
        }
    }

    @Test
    public void testStop() throws Exception {
        // Arrange – create and start the appender.
        TestAsyncAppender appender = new TestAsyncAppender();
        appender.setContext(new ContextBase());          // required by start()
        appender.setMaxFlushTime(200);                  // short timeout for the test (int, not long)
        appender.start();

        // The worker thread should be alive after start().
        assertTrue("Worker thread must be alive after start()", appender.getWorker().isAlive());

        // Act – stop the appender.
        appender.stop();

        // Assert – the worker thread must have terminated.
        assertFalse("Worker thread must be terminated after stop()", appender.getWorker().isAlive());

        // The stop() method should have logged an informational message about a successful flush.
        assertNotNull("Info message should be recorded", appender.infoMsg);
        assertThat(appender.infoMsg,
                Matchers.containsString("Queue flush finished successfully within timeout"));

        // No warning or error should have been recorded.
        assertNull("No warning should be recorded", appender.warnMsg);
        assertNull("No error should be recorded", appender.errorMsg);
        assertNull("No error throwable should be recorded", appender.errorThrowable);
    }
}
