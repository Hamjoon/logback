package ch.qos.logback.core;

import ch.qos.logback.core.helpers.NOPAppender;
import ch.qos.logback.core.read.ListAppender;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import ch.qos.logback.core.testUtil.DelayingListAppender;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
// corrected import
// import ch.qos.logback.core.status.StatusChecker;

// corrected import
@ExtendWith(MockitoExtension.class)
class AsyncAppenderBase_append_Test {

    private static ContextBase context;

    private static OnConsoleStatusListener consoleListener;

//     private static StatusChecker statusChecker;

    private AsyncAppenderBase<Integer> asyncAppenderBase;

    private ListAppender<Integer> listAppender;

    private DelayingListAppender<Integer> delayingListAppender;

    private TestableAsyncAppender<String> asyncAppender;

    // for Integer tests
    private ListAppender<Integer> intListAppender;

    // for String tests
    private ListAppender<String> stringListAppender;

    /**
     * A concrete {@link AsyncAppenderBase} that treats integers divisible by 3 as discardable.
     */
    static class LossyAsyncAppender extends AsyncAppenderBase<Integer> {

        @Override
        protected boolean isDiscardable(Integer i) {
            return (i % 3) == 0;
        }
    }

    /**
     * Concrete subclass of {@link AsyncAppenderBase} that records calls to
     * {@code preprocess} and can be instructed to simulate various conditions
     * (queue below threshold, discardable events, etc.).
     *
     * <p>It also exposes a tiny helper to inspect whether {@code put} actually
     * enqueued an element by looking at the internal {@code BlockingQueue}
     * via reflection.</p>
     */
    static class TestableAsyncAppender<E> extends AsyncAppenderBase<E> {

        private boolean preprocessCalled = false;

        private boolean forceQueueBelowThreshold = false;

        private boolean makeEventDiscardable = false;

        void setForceQueueBelowThreshold(boolean flag) {
            this.forceQueueBelowThreshold = flag;
        }

        void setMakeEventDiscardable(boolean flag) {
            this.makeEventDiscardable = flag;
        }

        @Override
        protected void preprocess(E eventObject) {
            preprocessCalled = true;
        }

        @Override
        public boolean isQueueBelowDiscardingThreshold() {
            // widened visibility to match base class
            return forceQueueBelowThreshold || super.isQueueBelowDiscardingThreshold();
        }

        @Override
        protected boolean isDiscardable(E eventObject) {
            return makeEventDiscardable || super.isDiscardable(eventObject);
        }

        boolean isPreprocessCalled() {
            return preprocessCalled;
        }

        boolean isPutCalled() throws Exception {
            Field f = AsyncAppenderBase.class.getDeclaredField("blockingQueue");
            f.setAccessible(true);
            @SuppressWarnings("unchecked")
            BlockingQueue<E> q = (BlockingQueue<E>) f.get(this);
            if (q == null) {
                return false;
            }
            return !q.isEmpty();
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        context = new ContextBase();
        consoleListener = new OnConsoleStatusListener();
        consoleListener.setContext(context);
        context.getStatusManager().add(consoleListener);
        consoleListener.start();
//         statusChecker = new StatusChecker(context);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Async appender under test (integer version)
        asyncAppenderBase = new AsyncAppenderBase<>();
        // ListAppender for Integer events
        intListAppender = new ListAppender<>();
        intListAppender.setContext(context);
        intListAppender.setName("int-list");
        intListAppender.start();
        // ListAppender for String events
        stringListAppender = new ListAppender<>();
        stringListAppender.setContext(context);
        stringListAppender.setName("string-list");
        stringListAppender.start();
        // Appender that deliberately delays processing (used for neverBlock test)
        delayingListAppender = new DelayingListAppender<>();
        delayingListAppender.setContext(context);
        delayingListAppender.setName("delaying");
        delayingListAppender.start();
        asyncAppenderBase.setContext(context);
        // Testable async appender (string version)
        asyncAppender = new TestableAsyncAppender<>();
        asyncAppender.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        if (asyncAppenderBase.isStarted()) {
            asyncAppenderBase.stop();
        }
        intListAppender.stop();
        stringListAppender.stop();
        delayingListAppender.stop();
        if (asyncAppender.isStarted()) {
            asyncAppender.stop();
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        consoleListener.stop();
        context.stop();
    }

    /**
     * Provides the matrix of test scenarios.
     */
    private static Stream<Arguments> appendScenarios() {
        return Stream.of(// 1. Discard when queue below threshold and event is discardable
        Arguments.of("Discard when queue below threshold and event is discardable", "event-discarded", true, true, false, false), // 2. Process when queue below threshold but event not discardable
        Arguments.of("Process when queue below threshold but event not discardable", "event-keep", true, false, true, true), // 3. Process when queue not below threshold and event discardable
        Arguments.of("Process when queue not below threshold and event discardable", "event-discardable", false, true, true, true), // 4. Process when queue not below threshold and event not discardable
        Arguments.of("Process when queue not below threshold and event not discardable", "event-normal", false, false, true, true), // 5. Handle null event object (no NPE, preprocess & put should be called)
        Arguments.of("Handle null event object", null, false, false, true, true), // 6. Never‑block mode does not affect early‑return logic
        Arguments.of("Never‑block mode does not affect early‑return logic", "event-discarded", true, true, false, false));
    }

    @Test
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    void append_queuesEventAndDispatchesToAttachedAppender() {
        asyncAppenderBase.addAppender(intListAppender);
        asyncAppenderBase.start();
        asyncAppenderBase.append(7);
        asyncAppenderBase.stop();
        assertFalse(intListAppender.isStarted(), "ListAppender should be stopped after asyncAppenderBase.stop()");
        assertTrue(intListAppender.list.contains(7), "ListAppender should have received the appended event");
        statusChecker.assertIsErrorFree();
    }

    @Test
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    void append_discardsEventWhenQueueBelowDiscardingThresholdAndEventIsDiscardable() {
        asyncAppenderBase = new LossyAsyncAppender();
        asyncAppenderBase.setContext(context);
        asyncAppenderBase.setDiscardingThreshold(2);
        asyncAppenderBase.addAppender(intListAppender);
        asyncAppenderBase.start();
        asyncAppenderBase.append(3);
        asyncAppenderBase.stop();
        assertTrue(intListAppender.list.isEmpty(), "Discardable event should have been dropped");
        statusChecker.assertIsErrorFree();
    }

    @Test
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    void append_neverBlockDoesNotHangWhenQueueIsFull() {
        asyncAppenderBase.setQueueSize(1);
        asyncAppenderBase.setNeverBlock(true);
        asyncAppenderBase.addAppender(delayingListAppender);
        asyncAppenderBase.start();
        asyncAppenderBase.append(1);
        long start = System.nanoTime();
        asyncAppenderBase.append(2);
        long elapsedMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
        asyncAppenderBase.stop();
        assertTrue(elapsedMs < 200, "append should not block when neverBlock is true (elapsed " + elapsedMs + " ms)");
        assertTrue(delayingListAppender.list.contains(1), "First event must be processed");
        statusChecker.assertIsErrorFree();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("appendScenarios")
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    void append_internalLogicVerification(String description, String event, boolean forceQueueBelowThreshold, boolean makeEventDiscardable, boolean expectPreprocess, boolean expectPut) throws Exception {
        asyncAppender.setForceQueueBelowThreshold(forceQueueBelowThreshold);
        asyncAppender.setMakeEventDiscardable(makeEventDiscardable);
        asyncAppender.addAppender(stringListAppender);
        asyncAppender.start();
        asyncAppender.append(event);
        asyncAppender.stop();
        assertEquals(expectPreprocess, asyncAppender.isPreprocessCalled(), "preprocess() call expectation failed for scenario: " + description);
        assertEquals(expectPut, asyncAppender.isPutCalled(), "put() call expectation failed for scenario: " + description);
        statusChecker.assertIsErrorFree();
    }

    @Test
    @DisplayName("Append before start throws NullPointerException")
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    void append_beforeStart_throwsNPE() {
        assertThrows(NullPointerException.class, () -> asyncAppender.append("any-event"), "Calling append() before start() should raise NPE");
    }

    @Test
    @DisplayName("Append with null event where isDiscardable throws NullPointerException")
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    void append_nullEvent_isDiscardableThrowsNPE() {
        TestableAsyncAppender<String> buggy = new TestableAsyncAppender<String>() {

            @Override
            protected boolean isDiscardable(String e) {
                // NPE when e is null
                return e.length() == 0;
            }
        };
        buggy.setContext(context);
        buggy.addAppender(stringListAppender);
        buggy.start();
        assertThrows(NullPointerException.class, () -> buggy.append(null), "isDiscardable(null) should propagate NPE");
        buggy.stop();
    }

    @Test
    @DisplayName("Append after stop throws IllegalStateException")
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    void append_afterStop_throwsIllegalState() {
        asyncAppender.addAppender(stringListAppender);
        asyncAppender.start();
        asyncAppender.stop();
        assertThrows(IllegalStateException.class, () -> asyncAppender.append("event-after-stop"), "Appending after stop() should raise IllegalStateException");
    }

    @Test
    @DisplayName("Append when queue is full and neverBlock is false throws IllegalStateException")
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    void append_queueFull_neverBlockFalse_throwsIllegalState() {
        asyncAppender.setQueueSize(1);
        asyncAppender.addAppender(stringListAppender);
        asyncAppender.start();
        asyncAppender.append("first");
        assertThrows(IllegalStateException.class, () -> asyncAppender.append("second"), "Appending to a full queue with neverBlock=false should raise IllegalStateException");
        asyncAppender.stop();
    }
}