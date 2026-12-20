package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.helpers.NOPAppender;
import ch.qos.logback.core.read.ListAppender;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.testUtil.DelayingListAppender;
import java.util.concurrent.TimeUnit;
import java.lang.reflect.Field;
// corrected import
// import ch.qos.logback.core.status.StatusChecker;

// corrected import
@ExtendWith(MockitoExtension.class)
class AsyncAppenderBase_stop_Test {

    /* --------------------------------------------------------------------- */
    private static Context context;

    private AsyncAppenderBase<Integer> asyncAppenderBase;

    private ListAppender<Integer> listAppender;

    private DelayingListAppender<Integer> delayingListAppender;

    private OnConsoleStatusListener consoleListener;

//     private StatusChecker statusChecker;

    @BeforeEach
    void setupBeforeEach() {
        // ----- Context & status infrastructure --------------------------------
        context = new ContextBase();
        consoleListener = new OnConsoleStatusListener();
        consoleListener.setContext(context);
        context.getStatusManager().add(consoleListener);
        consoleListener.start();
//         statusChecker = new StatusChecker(context);
        // ----- AsyncAppenderBase ------------------------------------------------
        asyncAppenderBase = new AsyncAppenderBase<>();
        asyncAppenderBase.setContext(context);
        // ----- ListAppender (used for normal successful shutdown) -------------
        listAppender = new ListAppender<>();
        listAppender.setContext(context);
        listAppender.setName("list");
        listAppender.start();
        // ----- DelayingListAppender (used to provoke a timeout) ---------------
        delayingListAppender = new DelayingListAppender<>();
        delayingListAppender.setContext(context);
        delayingListAppender.setName("delayed");
        delayingListAppender.start();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the async appender is stopped so that the worker thread does not
        // leak between tests.
        if (asyncAppenderBase.isStarted()) {
            asyncAppenderBase.stop();
        }
        // Stop auxiliary appenders.
        listAppender.stop();
        delayingListAppender.stop();
        // Clear status manager to avoid cross‑test contamination.
        context.getStatusManager().clear();
    }

    @Test
    @DisplayName("stop() on a non‑started appender does nothing")
    void stopWhenNotStarted() {
        // GIVEN – asyncAppenderBase has never been started
        Assertions.assertFalse(asyncAppenderBase.isStarted());
        // WHEN
        asyncAppenderBase.stop();
        // THEN – still not started and no status messages have been recorded
        Assertions.assertFalse(asyncAppenderBase.isStarted());
        statusChecker.assertIsErrorFree();
    }

    @Test
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    @DisplayName("normal shutdown flushes queued events")
    void normalShutdownFlushesEvents() {
        // GIVEN
        asyncAppenderBase.addAppender(listAppender);
        asyncAppenderBase.start();
        asyncAppenderBase.doAppend(1);
        asyncAppenderBase.doAppend(2);
        // WHEN
        asyncAppenderBase.stop();
        // THEN – listAppender received both events and the async appender is stopped
        Assertions.assertFalse(asyncAppenderBase.isStarted());
        Assertions.assertFalse(listAppender.isStarted());
        Assertions.assertTrue(listAppender.list.size() >= 2, "Expected at least 2 events, got " + listAppender.list.size());
        statusChecker.assertIsErrorFree();
        statusChecker.assertContainsMatch("Queue flush finished successfully within timeout");
    }

    @Test
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    @DisplayName("stop() on an empty queue completes without error")
    void emptyQueueShouldBeStoppable() {
        // GIVEN
        asyncAppenderBase.addAppender(listAppender);
        asyncAppenderBase.start();
        // WHEN
        asyncAppenderBase.stop();
        // THEN
        Assertions.assertFalse(asyncAppenderBase.isStarted());
        Assertions.assertFalse(listAppender.isStarted());
        Assertions.assertEquals(0, listAppender.list.size(), "No events should have been logged");
        statusChecker.assertIsErrorFree();
        statusChecker.assertContainsMatch("Queue flush finished successfully within timeout");
    }

    @Test
    @Timeout(value = 3, unit = TimeUnit.SECONDS)
    @DisplayName("stop() logs a warning when worker does not finish within maxFlushTime")
    void timeoutProducesWarning() {
        // GIVEN – use a delaying appender that holds the worker thread
        asyncAppenderBase.addAppender(delayingListAppender);
        // short timeout to trigger warning
        asyncAppenderBase.setMaxFlushTime(200);
        asyncAppenderBase.start();
        // Queue a single event; the worker will block inside the appender.
        asyncAppenderBase.doAppend(42);
        // WHEN
        asyncAppenderBase.stop();
        // THEN – the worker is still alive after join, a warning is emitted
        Assertions.assertFalse(asyncAppenderBase.isStarted());
        statusChecker.assertContainsMatch("Max queue flush timeout \\(200 ms\\) exceeded");
    }

    @Test
    @DisplayName("stop() does not leave the calling thread interrupted")
    void verifyInterruptionFlagWhenStopping_NOT_INTERRUPTED() {
        // GIVEN
        asyncAppenderBase.addAppender(listAppender);
        asyncAppenderBase.start();
        // Ensure the current thread is not interrupted before the call
        Assertions.assertFalse(Thread.currentThread().isInterrupted());
        // WHEN
        asyncAppenderBase.stop();
        // THEN – the interrupt flag of the calling thread must remain clear
        Assertions.assertFalse(Thread.currentThread().isInterrupted(), "Thread interrupt flag should be cleared after stop()");
    }

    @Test
    @DisplayName("stop() swallows interruption of the worker thread")
    void verifyWorkerInterruptionIsSwallowed() throws InterruptedException {
        // GIVEN – a worker that will be interrupted while processing
        asyncAppenderBase.addAppender(delayingListAppender);
        asyncAppenderBase.start();
        // Let the worker thread start and block inside the delaying appender
        Thread.sleep(50);
        // WHEN – interrupt the worker thread directly (simulating a sub‑appender
        // consuming the interrupt)
        asyncAppenderBase.worker.interrupt();
        asyncAppenderBase.stop();
        // THEN – the worker thread should have cleared its interrupt flag
        // (i.e., isInterrupted() returns false) and stop() completes normally.
        Assertions.assertFalse(asyncAppenderBase.worker.isInterrupted(), "Worker interrupt flag should be cleared by stop()");
        Assertions.assertFalse(asyncAppenderBase.isStarted());
    }

    @Test
    @DisplayName("stop() logs an error when join() throws InterruptedException")
    void stopWhenJoinThrowsInterruptedException() throws Exception {
        // GIVEN – start the appender and then interrupt the calling thread so that
        // the join inside stop() throws InterruptedException.
        asyncAppenderBase.addAppender(listAppender);
        asyncAppenderBase.start();
        // Interrupt the current thread before invoking stop()
        Thread.currentThread().interrupt();
        // WHEN
        asyncAppenderBase.stop();
        // Clear the interrupt flag for subsequent tests
        Thread.interrupted();
        // THEN – an error status containing the expected message is recorded
        statusChecker.assertContainsMatch("Failed to join worker thread");
        statusChecker.assertContainsMatch("queued events may be discarded");
    }

    @Test
    @DisplayName("stop() throws IllegalArgumentException when maxFlushTime is negative")
    void stopWithNegativeMaxFlushTime() {
        // GIVEN – configure a negative timeout
        asyncAppenderBase.addAppender(listAppender);
        asyncAppenderBase.setMaxFlushTime(-100);
        asyncAppenderBase.start();
        // WHEN / THEN – the call to stop() propagates the IllegalArgumentException
        Assertions.assertThrows(IllegalArgumentException.class, () -> asyncAppenderBase.stop(), "Expected IllegalArgumentException when join is invoked with a negative timeout");
    }
}