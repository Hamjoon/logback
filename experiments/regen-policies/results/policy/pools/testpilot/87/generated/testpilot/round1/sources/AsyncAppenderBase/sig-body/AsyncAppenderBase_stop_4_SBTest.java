package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.util.InterruptUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.concurrent.BlockingQueue;
import java.util.List;
import java.util.ArrayList;

/**
 * Tests the {@code stop()} method of {@link AsyncAppenderBase}.
 */
public class AsyncAppenderBase_stop_4_SBTest {

    /**
     * Concrete subclass that exposes internal fields and captures log messages.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<Object> {

        final List<String> warnings = new ArrayList<>();
        final List<String> infos   = new ArrayList<>();
        final List<String> errors  = new ArrayList<>();

        @Override
        protected void startInternal() {
            // Prevent the real worker thread from being started.
        }

        @Override
        protected void stopInternal() {
            // No‑op – we only want to test the logic in {@code stop()}.
        }

        @Override
        public void addWarn(String msg) {
            warnings.add(msg);
        }

        @Override
        public void addInfo(String msg) {
            infos.add(msg);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            errors.add(msg);
        }

        // Helper setters for the protected fields used by stop()
        void setWorker(Thread t) {
            this.worker = t;
        }

        void setBlockingQueue(BlockingQueue<Object> q) {
            this.blockingQueue = q;
        }

        void setMaxFlushTime(long t) {
            this.maxFlushTime = t;
        }
    }

    @Test
    public void testStop() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Create a spy Thread so we can verify calls to interrupt() and join().
        Thread realThread = new Thread() {
            @Override public void run() { /* no work */ }
        };
        Thread worker = Mockito.spy(realThread);

        // The worker should be reported as still alive after join() to trigger the warning path.
        Mockito.doNothing().when(worker).interrupt();
        Mockito.doNothing().when(worker).join(Mockito.anyLong());
        Mockito.when(worker.isAlive()).thenReturn(true);

        // Mock a blocking queue with a known size (used only for the warning message).
        @SuppressWarnings("unchecked")
        BlockingQueue<Object> queue = Mockito.mock(BlockingQueue.class);
        Mockito.when(queue.size()).thenReturn(5);

        // Assemble the test appender.
        TestAsyncAppender appender = new TestAsyncAppender();
        appender.setWorker(worker);
        appender.setBlockingQueue(queue);
        appender.setMaxFlushTime(10L);          // short timeout for the test
        appender.start();                       // marks the appender as started

        // ----- Act -----------------------------------------------------------
        appender.stop();

        // ----- Assert ---------------------------------------------------------
        // Verify that the worker thread was interrupted and joined with the configured timeout.
        Mockito.verify(worker).interrupt();
        Mockito.verify(worker).join(10L);

        // Because the mocked thread reports being alive, a warning must have been recorded.
        assertEquals("Exactly one warning should be logged", 1, appender.warnings.size());
        assertThat("Warning should mention the timeout", appender.warnings.get(0),
                Matchers.containsString("Max queue flush timeout"));

        // No informational message should be logged in this branch.
        assertTrue("No info messages expected", appender.infos.isEmpty());

        // No error messages should be logged either.
        assertTrue("No error messages expected", appender.errors.isEmpty());
    }
}
