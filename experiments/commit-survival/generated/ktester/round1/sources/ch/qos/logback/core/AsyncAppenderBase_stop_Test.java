import java.lang.reflect.Field;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
// import ch.qos.logback.core.AsyncAppenderBase.Worker;
import ch.qos.logback.core.read.ListAppender;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.status.Status;

@ExtendWith(MockitoExtension.class)
class AsyncAppenderBase_stop_Test {

    /* --------------------------------------------------------------------- *
    Shared test fixtures
    ---------------------------------------------------------------------
     */
//     private Context context;

//     private AsyncAppenderBase<Integer> asyncAppenderBase;

    private ListAppender<Integer> listAppender;

    private OnConsoleStatusListener consoleListener;

    private StatusChecker statusChecker;

//     class LocalSlowStoppingAsyncAppender extends AsyncAppenderBase<Integer> {

//         @Override
//         public void start() {
//             super.start();
//             worker = new Worker() {
// 
//                 @Override
//                 public void run() {
//                     try {
//                         Thread.sleep(10_000);
//                     } catch (InterruptedException ignored) {
//                     }
//                 }
//             };
//             worker.setName("slow-worker");
//             worker.start();
//         }
    }

    /**
     * Minimal test‑utility that inspects the {@link Context}'s {@link ch.qos.logback.core.status.StatusManager}
     * for the assertions used in the test suite.
     */
    static class StatusChecker {

//         private final Context ctx;

//         StatusChecker(Context ctx) {
            this.ctx = ctx;
        }

        void assertIsErrorFree() {
            Assertions.assertTrue(getErrorMessages().isEmpty(), "No error status should have been recorded");
        }

        int matchCount(String substring) {
            return (int) ctx.getStatusManager().getCopyOfStatusList().stream().filter(s -> s.getMessage() != null && s.getMessage().contains(substring)).count();
        }

        List<Status> getStatusList() {
            return ctx.getStatusManager().getCopyOfStatusList();
        }

        List<String> getErrorMessages() {
            return ctx.getStatusManager().getCopyOfStatusList().stream().filter(s -> s.getLevel() == Status.ERROR).map(Status::getMessage).toList();
        }
    }

    /**
     * A variant of {@link AsyncAppenderBase} whose worker thread deliberately
     * ignores interruption, allowing us to test timeout handling.
     */
//     class SlowStoppingAsyncAppender extends AsyncAppenderBase<Integer> {

//         @Override
//         public void start() {
//             // Normal start logic creates the worker.
//             super.start();
//             // Replace the worker with a custom one that sleeps for a long time
//             // and does not react to interruption.
//             worker = new Worker() {
// 
//                 @Override
//                 public void run() {
//                     try {
//                         Thread.sleep(10_000);
//                     } catch (InterruptedException ignored) {
//                         // keep the thread alive
//                     }
//                 }
//             };
//             worker.setName("slow-worker");
//             worker.start();
//         }
    }

//     class LocalSlowStoppingAsyncAppender extends AsyncAppenderBase<Integer> {

        @Override
        public void start() {
            super.start();
            worker = new Worker() {

                @Override
                public void run() {
                    try {
                        Thread.sleep(10_000);
                    } catch (InterruptedException ignored) {
                    }
                }
            };
            worker.setName("slow-worker");
            worker.start();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // ----- Context -------------------------------------------------------
//         context = new ContextBase();
        // ----- AsyncAppenderBase ---------------------------------------------
//         asyncAppenderBase = new AsyncAppenderBase<>();
        asyncAppenderBase.setContext(context);
        // ----- A real appender that stores events -----------------------------
        listAppender = new ListAppender<>();
        listAppender.setContext(context);
        listAppender.setName("list");
        listAppender.start();
        // ----- Status infrastructure -----------------------------------------
        consoleListener = new OnConsoleStatusListener();
        consoleListener.setContext(context);
        context.getStatusManager().add(consoleListener);
        consoleListener.start();
        statusChecker = new StatusChecker(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the async appender is stopped so that a stray worker thread does
        // not survive beyond the test.
        if (asyncAppenderBase.isStarted()) {
            asyncAppenderBase.stop();
        }
        // Clean status manager for the next test.
        context.getStatusManager().clear();
    }

    /**
     * Verify that {@code stop()} flushes the queue, stops the attached appender
     * and leaves the {@code AsyncAppenderBase} in a stopped state.
     */
    @Test
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    void stopFlushesQueueAndStopsAppender() {
        // GIVEN
        asyncAppenderBase.addAppender(listAppender);
        asyncAppenderBase.start();
        asyncAppenderBase.doAppend(1);
        asyncAppenderBase.doAppend(2);
        asyncAppenderBase.doAppend(3);
        // WHEN
        asyncAppenderBase.stop();
        // THEN
        Assertions.assertFalse(listAppender.isStarted(), "The attached appender should be stopped after AsyncAppenderBase.stop()");
        Assertions.assertEquals(3, listAppender.list.size(), "All queued events must be delivered to the attached appender");
        Assertions.assertFalse(asyncAppenderBase.isStarted(), "AsyncAppenderBase should be stopped after invoking stop()");
        Assertions.assertFalse(asyncAppenderBase.worker.isAlive(), "Worker thread must have terminated after stop()");
        statusChecker.assertIsErrorFree();
    }

    /**
     * Verify that {@code stop()} does not leave the calling thread with its
     * interrupt flag set. This matches the expectation expressed in the original
     * test suite (see {@code verifyInterruptionFlagWhenStopping_NOT_INTERUPPTED}).
     */
    @Test
    void stopDoesNotLeaveCurrentThreadInterrupted() {
        // GIVEN
        asyncAppenderBase.addAppender(listAppender);
        asyncAppenderBase.start();
        // clear flag if set
        Thread.interrupted();
        // WHEN
        asyncAppenderBase.stop();
        // THEN
        Assertions.assertFalse(Thread.currentThread().isInterrupted(), "The current thread's interrupt flag must be cleared after stop()");
    }

    /**
     * Verify that when the worker thread does not finish within the configured
     * {@code maxFlushTime}, a warning is logged.  The test forces a timeout by
     * using a custom {@code AsyncAppenderBase} whose worker deliberately ignores
     * interruption.
     */
//     @Test
//     @Timeout(value = 3, unit = TimeUnit.SECONDS)
//     void stopLogsWarningWhenWorkerDoesNotTerminateInTime() throws Exception {
//         // GIVEN – a subclass that replaces the worker with a never‑ending thread
//         class LocalSlowStoppingAsyncAppender extends AsyncAppenderBase<Integer> {
// 
//             @Override
//             public void start() {
//                 super.start();
//                 worker = new Worker() {
// 
//                     @Override
//                     public void run() {
//                         try {
//                             Thread.sleep(10_000);
//                         } catch (InterruptedException ignored) {
//                         }
//                     }
//                 };
//                 worker.setName("slow-worker");
//                 worker.start();
//             }
//         }
//         LocalSlowStoppingAsyncAppender slowAppender = new LocalSlowStoppingAsyncAppender();
//         slowAppender.setContext(context);
//         slowAppender.addAppender(listAppender);
//         // Reduce the flush timeout to make the test fast.
//         slowAppender.setMaxFlushTime(50);
//         slowAppender.start();
//         // Queue a single event so that the worker has something to process.
//         slowAppender.doAppend(42);
//         // WHEN
//         slowAppender.stop();
//         // THEN – a warning about the timeout must be present.
//         Assertions.assertTrue(statusChecker.matchCount("Max queue flush timeout") > 0, "A warning about the max queue flush timeout should be logged");
//         Assertions.assertFalse(slowAppender.isStarted(), "The async appender must be stopped");
//     }

    /**
     * {@code stop()} when the appender has never been started.
     * Expected: the method returns immediately without touching the worker,
     * without logging any status messages and without calling {@code super.stop()}.
     */
    @Test
    void stopWhenAppenderNotStartedDoesNothing() {
        // GIVEN – asyncAppenderBase is freshly created and therefore not started.
        Assertions.assertFalse(asyncAppenderBase.isStarted(), "Pre‑condition: AsyncAppenderBase must not be started");
        // WHEN
        asyncAppenderBase.stop();
        // THEN – nothing should have happened.
        Assertions.assertFalse(asyncAppenderBase.isStarted(), "AsyncAppenderBase must remain not started");
        Assertions.assertFalse(asyncAppenderBase.worker.isAlive(), "Worker thread must not be alive");
        Assertions.assertFalse(asyncAppenderBase.worker.isInterrupted(), "Worker thread must not be interrupted");
        Assertions.assertEquals(0, statusChecker.getStatusList().size(), "No status messages should be produced when stop() is called on a non‑started appender");
    }

    /**
     * {@code stop()} when the current thread is interrupted while waiting for
     * {@code worker.join(maxFlushTime)}. The method should catch the
     * {@link InterruptedException}, log an error containing the remaining queue
     * size and continue without propagating the exception.
     */
    @Test
    void stopWhenJoinIsInterruptedLogsError() throws Exception {
        // GIVEN – start the appender and keep the worker alive.
        asyncAppenderBase.addAppender(listAppender);
        asyncAppenderBase.start();
        asyncAppenderBase.doAppend(99);
        Thread.currentThread().interrupt();
        // WHEN
        asyncAppenderBase.stop();
        // THEN – an error status must be present and contain the remaining queue size.
        Assertions.assertTrue(statusChecker.matchCount("Failed to join worker thread") > 0, "An error about the interrupted join should be logged");
        Assertions.assertTrue(statusChecker.getErrorMessages().stream().anyMatch(msg -> msg.matches(".*\\b1\\b.*")), "Error message should contain the remaining queue size");
        Assertions.assertFalse(Thread.currentThread().isInterrupted(), "The current thread's interrupt flag must be cleared after stop()");
    }

    /**
     * {@code stop()} with a negative {@code maxFlushTime}.  {@link Thread#join(long)}
     * throws {@link IllegalArgumentException} for a negative timeout, which is not
     * caught by {@code stop()}. The exception should propagate to the caller.
     */
    @Test
    void stopWithNegativeMaxFlushTimePropagatesIllegalArgumentException() {
        // GIVEN – start the appender so that the worker thread exists.
        asyncAppenderBase.addAppender(listAppender);
        asyncAppenderBase.start();
        asyncAppenderBase.setMaxFlushTime(-10);
        // WHEN / THEN – the IllegalArgumentException from Thread.join should be thrown.
        Assertions.assertThrows(IllegalArgumentException.class, () -> asyncAppenderBase.stop(), "Calling stop() with a negative maxFlushTime must throw IllegalArgumentException");
    }

    /**
     * {@code stop()} when the internal {@code blockingQueue} field is {@code null}.
     * This situation can be forced via reflection after the appender has been
     * started.  The method will try to access {@code blockingQueue.size()} and
     * therefore throw a {@link NullPointerException}.
     */
//     @Test
//     void stopWhenBlockingQueueIsNullThrowsNPE() throws Exception {
//         // GIVEN – start the appender so that the queue is created.
//         asyncAppenderBase.addAppender(listAppender);
//         asyncAppenderBase.start();
//         // Use reflection to nullify the package‑private field.
//         Field queueField = AsyncAppenderBase.class.getDeclaredField("blockingQueue");
//         queueField.setAccessible(true);
//         queueField.set(asyncAppenderBase, null);
//         // WHEN / THEN – a NullPointerException should be thrown.
//         Assertions.assertThrows(NullPointerException.class, () -> asyncAppenderBase.stop(), "Accessing a null blockingQueue inside stop() must throw NPE");
//     }

    /**
     * {@code stop()} when the {@code context} field is {@code null}.  The
     * construction of {@link InterruptUtil} will dereference the context and
     * therefore throw a {@link NullPointerException}.
     */
//     @Test
//     void stopWhenContextIsNullThrowsNPE() throws Exception {
//         // GIVEN – start the appender so that we enter the stop() body.
//         asyncAppenderBase.addAppender(listAppender);
//         asyncAppenderBase.start();
//         // Nullify the context via reflection.
//         Field ctxField = AsyncAppenderBase.class.getSuperclass().getDeclaredField("context");
//         ctxField.setAccessible(true);
//         ctxField.set(asyncAppenderBase, null);
//         // WHEN / THEN – NPE from new InterruptUtil(context)
//         Assertions.assertThrows(NullPointerException.class, () -> asyncAppenderBase.stop(), "Calling stop() with a null context must throw NullPointerException");
//     }
}