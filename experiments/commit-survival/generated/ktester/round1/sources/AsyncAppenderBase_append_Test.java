package ch.qos.logback.core;

import ch.qos.logback.core.helpers.NOPAppender;
import ch.qos.logback.core.read.ListAppender;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.testUtil.DelayingListAppender;
import ch.qos.logback.core.testUtil.NPEAppender;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import org.mockito.Mock;
import java.lang.reflect.Field;
import java.util.concurrent.BlockingQueue;
import java.util.function.Predicate;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AsyncAppenderBase_append_Test {

    /* --------------------------------------------------------------------- *
     *  Shared fixtures (created once for the whole test run)                *
     * --------------------------------------------------------------------- */
    private static Context context;

    private static OnConsoleStatusListener consoleListener;

//     private static StatusChecker statusChecker;

    /* --------------------------------------------------------------------- *
     *  Per‑test fixtures                                                    *
     * --------------------------------------------------------------------- */
    private AsyncAppenderBase<Integer> asyncAppender;

    private ListAppender<Integer> listAppender;

    /**
     * Helper subclass that records whether {@code preprocess()} was invoked
     * and allows the test to control the result of {@code isDiscardable()}.
     */
    static class TestableAsyncAppender extends AsyncAppenderBase<String> {

        volatile boolean preprocessCalled = false;

        Predicate<String> discardablePredicate = s -> false;

        @Override
        protected void preprocess(String eventObject) {
            preprocessCalled = true;
            super.preprocess(eventObject);
        }

        @Override
        protected boolean isDiscardable(String eventObject) {
            return discardablePredicate.test(eventObject);
        }

        void reset() {
            preprocessCalled = false;
        }

        boolean wasPreprocessCalled() {
            return preprocessCalled;
        }
    }

    /**
     * A concrete AsyncAppenderBase that treats multiples of three as discardable.
     */
    static class LossyAsyncAppender extends AsyncAppenderBase<Integer> {

        @Override
        protected boolean isDiscardable(Integer i) {
            return i % 3 == 0;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        context = new ContextBase();
        consoleListener = new OnConsoleStatusListener();
        consoleListener.setContext(context);
        context.getStatusManager().add(consoleListener);
        consoleListener.start();
    }

    @BeforeEach
    void setupBeforeEach() {
        asyncAppender = new AsyncAppenderBase<>();
        asyncAppender.setContext(context);
        listAppender = new ListAppender<>();
        listAppender.setContext(context);
        listAppender.setName("list");
        listAppender.start();
        asyncAppender.addAppender(listAppender);
    }

    @AfterEach
    void teardownAfterEach() {
        // Stop the async appender first – it flushes the queue.
        asyncAppender.stop();
        // Ensure the attached appender is also stopped.
        listAppender.stop();
    }

    @AfterAll
    static void teardownAfterAll() {
        consoleListener.stop();
    }

    /**
     * Simple busy‑wait that checks a condition periodically until it becomes true
     * or the timeout elapses.
     */
    private void awaitCondition(java.util.function.BooleanSupplier condition, long timeoutMs) {
        long deadline = System.currentTimeMillis() + timeoutMs;
        while (System.currentTimeMillis() < deadline) {
            if (condition.getAsBoolean()) {
                return;
            }
            try {
                Thread.sleep(10);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    @Test
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    void appendShouldDeliverEventToAttachedAppender() {
        asyncAppender.start();
        asyncAppender.append(42);
        // The worker thread is asynchronous – give it a short time to process.
        awaitCondition(() -> listAppender.list.size() >= 1, 500);
        Assertions.assertEquals(1, listAppender.list.size(), "Exactly one event should have been delivered");
        Assertions.assertEquals(Integer.valueOf(42), listAppender.list.get(0));
    }

    @Test
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    void appendRespectsDiscardingThreshold_WithDiscardableEvent() {
        // Use a subclass that marks multiples of 3 as discardable.
        AsyncAppenderBase<Integer> lossy = new LossyAsyncAppender();
        lossy.setContext(context);
        lossy.addAppender(listAppender);
        // tiny queue to trigger discarding quickly
        lossy.setQueueSize(2);
        // start discarding when 1 element left
        lossy.setDiscardingThreshold(1);
        lossy.start();
        // Fill the queue with a non‑discardable event (1) – it occupies the queue.
        lossy.append(1);
        // Now append a discardable event (3). Because the queue is below the
        // discarding threshold and the event is discardable, it must be dropped.
        lossy.append(3);
        // Give the worker a moment to process the first element.
        awaitCondition(() -> listAppender.list.size() >= 1, 500);
        Assertions.assertEquals(1, listAppender.list.size(), "Only the non‑discardable event should have been processed");
        Assertions.assertEquals(Integer.valueOf(1), listAppender.list.get(0));
        lossy.stop();
    }

    @Test
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    void neverBlockTrueDoesNotHangWhenQueueIsFull() {
        // queue can hold only one element
        asyncAppender.setQueueSize(1);
        asyncAppender.setNeverBlock(true);
        asyncAppender.start();
        // First event occupies the queue.
        asyncAppender.append(10);
        // Second event would block in a normal configuration; with neverBlock=true
        // it must return immediately (the event may be dropped).
        asyncAppender.append(20);
        // Wait a bit – the worker will eventually process the first element.
        awaitCondition(() -> listAppender.list.size() >= 1, 500);
        // At least the first element must have been delivered.
        Assertions.assertTrue(listAppender.list.contains(10), "The first event should have been processed");
        // The second event may be missing – we only assert that the call returned.
    }

    @Test
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    void stopFlushesRemainingEvents() {
        asyncAppender.start();
        asyncAppender.append(99);
        asyncAppender.append(100);
        // Stop while events are still in the queue.
        asyncAppender.stop();
        // After stop the worker should have flushed the remaining events.
        Assertions.assertTrue(listAppender.list.contains(99));
        Assertions.assertTrue(listAppender.list.contains(100));
    }

    @Test
    @DisplayName("early discard when queue below threshold and event is discardable")
    void earlyDiscardWhenBelowThresholdAndDiscardable() {
        TestableAsyncAppender appender = new TestableAsyncAppender();
        appender.setContext(context);
        ListAppender<String> la = new ListAppender<>();
        la.setContext(context);
        la.setName("list");
        la.start();
        appender.addAppender(la);
        // configure discarding threshold = 1, queue size = 2
        appender.setQueueSize(2);
        appender.setDiscardingThreshold(1);
        appender.start();
        // fill the queue with a non‑discardable event
        // not discardable
        appender.append("first");
        // make next event discardable
        appender.discardablePredicate = s -> true;
        // now append a discardable event – should be dropped
        appender.append("test-event-1");
        // give the worker a moment to process the first element
        awaitCondition(() -> la.list.size() >= 1, 500);
        assertFalse(appender.wasPreprocessCalled(), "preprocess() must NOT have been called for the discarded event");
        assertEquals(1, la.list.size(), "Only the first (non‑discardable) event should be delivered");
        assertEquals("first", la.list.get(0));
    }

    @Test
    @DisplayName("normal processing when queue not below threshold (event discardable)")
    void normalProcessingWhenQueueNotBelowThresholdDiscardable() {
        TestableAsyncAppender appender = new TestableAsyncAppender();
        appender.setContext(context);
        ListAppender<String> la = new ListAppender<>();
        la.setContext(context);
        la.setName("list");
        la.start();
        appender.addAppender(la);
        // discardingThreshold = 0, queue empty => not below threshold
        appender.setQueueSize(2);
        appender.setDiscardingThreshold(0);
        // all events discardable
        appender.discardablePredicate = s -> true;
        appender.start();
        appender.append("test-event-2");
        awaitCondition(() -> la.list.size() >= 1, 500);
        assertTrue(appender.wasPreprocessCalled(), "preprocess() must have been called when queue is not below threshold");
        assertEquals(1, la.list.size());
        assertEquals("test-event-2", la.list.get(0));
    }

    @Test
    @DisplayName("normal processing when queue below threshold (event not discardable)")
    void normalProcessingWhenQueueBelowThresholdNotDiscardable() {
        TestableAsyncAppender appender = new TestableAsyncAppender();
        appender.setContext(context);
        ListAppender<String> la = new ListAppender<>();
        la.setContext(context);
        la.setName("list");
        la.start();
        appender.addAppender(la);
        // threshold = 1, queue size = 2, fill one element
        appender.setQueueSize(2);
        appender.setDiscardingThreshold(1);
        // events not discardable
        appender.discardablePredicate = s -> false;
        appender.start();
        // occupies queue
        appender.append("first");
        // now queue is below threshold, but event is not discardable
        appender.append("test-event-3");
        awaitCondition(() -> la.list.size() >= 2, 500);
        assertTrue(appender.wasPreprocessCalled(), "preprocess() must have been called because event is not discardable");
        assertEquals(2, la.list.size());
        assertEquals("test-event-3", la.list.get(1));
    }

    @Test
    @DisplayName("normal processing when both conditions are false")
    void normalProcessingWhenBothConditionsFalse() {
        TestableAsyncAppender appender = new TestableAsyncAppender();
        appender.setContext(context);
        ListAppender<String> la = new ListAppender<>();
        la.setContext(context);
        la.setName("list");
        la.start();
        appender.addAppender(la);
        // leave discardingThreshold undefined (default) → isQueueBelowDiscardingThreshold() false
        appender.setQueueSize(2);
        // not discardable
        appender.discardablePredicate = s -> false;
        appender.start();
        appender.append("test-event-4");
        awaitCondition(() -> la.list.size() >= 1, 500);
        assertTrue(appender.wasPreprocessCalled(), "preprocess() must have been called when both guard conditions are false");
        assertEquals(1, la.list.size());
        assertEquals("test-event-4", la.list.get(0));
    }

    @Test
    @DisplayName("discardingThreshold undefined (default) with full queue and discardable event")
    void undefinedThresholdFullQueueDiscardable() {
        TestableAsyncAppender appender = new TestableAsyncAppender();
        appender.setContext(context);
        ListAppender<String> la = new ListAppender<>();
        la.setContext(context);
        la.setName("list");
        la.start();
        appender.addAppender(la);
        // queue size 1 → full after first element
        appender.setQueueSize(1);
        // keep discardingThreshold undefined (default)
        // discardable
        appender.discardablePredicate = s -> true;
        appender.start();
        // first element occupies the queue
        appender.append("first");
        // second (discardable) element – early‑discard must NOT fire
        appender.append("event-discardable-full-queue");
        awaitCondition(() -> la.list.size() >= 2, 1000);
        assertTrue(appender.wasPreprocessCalled(), "preprocess() must be called even when queue is full and threshold undefined");
        assertEquals(2, la.list.size());
        assertEquals("event-discardable-full-queue", la.list.get(1));
    }

    @Test
    @DisplayName("discardingThreshold set to 0 with one element in queue and discardable event")
    void thresholdZeroQueueOneElementDiscardable() {
        TestableAsyncAppender appender = new TestableAsyncAppender();
        appender.setContext(context);
        ListAppender<String> la = new ListAppender<>();
        la.setContext(context);
        la.setName("list");
        la.start();
        appender.addAppender(la);
        appender.setQueueSize(2);
        // any non‑empty queue is below threshold
        appender.setDiscardingThreshold(0);
        // discardable
        appender.discardablePredicate = s -> true;
        appender.start();
        // occupy the queue
        appender.append("first");
        // now discardable event should be dropped
        appender.append("event-discardable-threshold-zero");
        awaitCondition(() -> la.list.size() >= 1, 500);
        assertFalse(appender.wasPreprocessCalled(), "preprocess() must NOT be called when threshold=0 and queue already has an element");
        assertEquals(1, la.list.size());
        assertEquals("first", la.list.get(0));
    }

    @Test
    @DisplayName("null eventObject handling")
    void nullEventObjectIsIgnored() {
        TestableAsyncAppender appender = new TestableAsyncAppender();
        appender.setContext(context);
        ListAppender<String> la = new ListAppender<>();
        la.setContext(context);
        la.setName("list");
        la.start();
        appender.addAppender(la);
        appender.start();
        // null event – should be ignored safely
        appender.append(null);
        // give a moment for any background processing (there should be none)
        awaitCondition(() -> la.list.size() > 0, 200);
        assertFalse(appender.wasPreprocessCalled(), "preprocess() must NOT be called for a null event");
        assertEquals(0, la.list.size(), "No event should be delivered for a null input");
    }

    @Test
    @DisplayName("append after stop() called")
    void appendAfterStopIsNoOp() {
        TestableAsyncAppender appender = new TestableAsyncAppender();
        appender.setContext(context);
        ListAppender<String> la = new ListAppender<>();
        la.setContext(context);
        la.setName("list");
        la.start();
        appender.addAppender(la);
        appender.start();
        // stop the appender
        appender.stop();
        // attempt to append after stop
        appender.append("event-after-stop");
        // give a moment – nothing should happen
        awaitCondition(() -> la.list.size() > 0, 200);
        assertFalse(appender.wasPreprocessCalled(), "preprocess() must NOT be called after the appender has been stopped");
        assertEquals(0, la.list.size(), "No events should be delivered after stop()");
    }

    @Test
    @DisplayName("neverBlock true with full queue and non‑discardable event")
    void neverBlockTrueFullQueueNonDiscardable() {
        TestableAsyncAppender appender = new TestableAsyncAppender();
        appender.setContext(context);
        ListAppender<String> la = new ListAppender<>();
        la.setContext(context);
        la.setName("list");
        la.start();
        appender.addAppender(la);
        appender.setQueueSize(1);
        appender.setNeverBlock(true);
        // non‑discardable
        appender.discardablePredicate = s -> false;
        appender.start();
        // first element occupies the queue
        appender.append("first");
        // second element should not block even though queue is full
        appender.append("event-non-discardable-neverblock");
        // both events should eventually appear
        awaitCondition(() -> la.list.size() >= 2, 1000);
        assertTrue(appender.wasPreprocessCalled(), "preprocess() must be called for the non‑discardable event");
        assertEquals(2, la.list.size());
        assertTrue(la.list.contains("first"));
        assertTrue(la.list.contains("event-non-discardable-neverblock"));
    }

    @Test
    @DisplayName("invoke before start() called")
    void appendBeforeStartThrowsNPE() {
        AsyncAppenderBase<String> appender = new AsyncAppenderBase<>();
        appender.setContext(context);
        // do NOT start the appender
        assertThrows(NullPointerException.class, () -> appender.append("pre-start-event"), "Calling append() before start() should result in NPE because the queue is not initialised");
    }

    @Test
    @DisplayName("isDiscardable throws RuntimeException")
    void isDiscardableThrowsRuntimeException() {
        AsyncAppenderBase<String> appender = new AsyncAppenderBase<String>() {

            @Override
            protected boolean isDiscardable(String eventObject) {
                throw new RuntimeException("simulated isDiscardable failure");
            }
        };
        appender.setContext(context);
        appender.start();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> appender.append("event-discardable-exception"), "Exception from isDiscardable should propagate");
        assertEquals("simulated isDiscardable failure", ex.getMessage());
    }

    @Test
    @DisplayName("preprocess throws RuntimeException")
    void preprocessThrowsRuntimeException() {
        AsyncAppenderBase<String> appender = new AsyncAppenderBase<String>() {

            @Override
            protected void preprocess(String eventObject) {
                throw new RuntimeException("simulated preprocess failure");
            }
        };
        appender.setContext(context);
        appender.start();
        RuntimeException ex = assertThrows(RuntimeException.class, () -> appender.append("event-preprocess-exception"), "Exception from preprocess should propagate and put() must not be called");
        assertEquals("simulated preprocess failure", ex.getMessage());
    }

    @Test
    @DisplayName("put throws IllegalStateException")
    void putThrowsIllegalStateException() throws Exception {
        // Use the testable subclass so we can check that preprocess was invoked.
        TestableAsyncAppender appender = new TestableAsyncAppender();
        appender.setContext(context);
        appender.start();
        // Replace the private BlockingQueue with a mock that throws on put().
        Field queueField = AsyncAppenderBase.class.getDeclaredField("blockingQueue");
        queueField.setAccessible(true);
        @SuppressWarnings("unchecked")
        BlockingQueue<String> mockQueue = mock(BlockingQueue.class);
        doThrow(new IllegalStateException("simulated put failure")).when(mockQueue).put(anyString());
        queueField.set(appender, mockQueue);
        // The event is non‑discardable, so preprocess should run before the failure.
        appender.discardablePredicate = s -> false;
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> appender.append("event-put-exception"), "Exception from put() should propagate after preprocess");
        assertEquals("simulated put failure", ex.getMessage());
        assertTrue(appender.wasPreprocessCalled(), "preprocess() must have been called before the put() exception");
    }
}