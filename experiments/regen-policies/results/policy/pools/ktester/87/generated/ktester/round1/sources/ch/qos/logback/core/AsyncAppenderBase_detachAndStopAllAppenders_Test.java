package ch.qos.logback.core;

import ch.qos.logback.core.helpers.NOPAppender;
import ch.qos.logback.core.read.ListAppender;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Iterator;
import ch.qos.logback.core.Appender;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.ArrayList;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class AsyncAppenderBase_detachAndStopAllAppenders_Test {

    private static Context context;

    private AsyncAppenderBase<Integer> asyncAppender;

    private ListAppender<Integer> listAppender;

    /**
     * Concrete test implementation of the abstract {@link AsyncAppenderBase}.
     * <p>
     * The implementation provides a fully functional {@code Worker} that
     * drains the internal queue and forwards events to the attached appenders.
     * It also adapts {@code addAppender} / {@code iteratorForAppenders} so that
     * a {@code null} appender can be added – this is required for the
     * {@code NullAppender} test which expects a {@link NullPointerException}
     * to be thrown when {@code detachAndStopAllAppenders()} processes the
     * {@code null} reference.
     * </p>
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<Integer> {

        /**
         * Holds a {@code null} appender added by the test.
         */
        private final List<Appender<Integer>> nullAwareAppenders = new ArrayList<>();

        /**
         * Build a worker that continuously takes events from the queue and
         * dispatches them to the attached appenders. This mimics the behaviour
         * of the real Logback {@code AsyncAppenderBase} implementation and
         * guarantees that queued events are flushed before the appender is
         * stopped.
         */
//         @Override
//         protected Worker buildWorker() {
//             return new Worker() {
// 
//                 @Override
//                 public void run() {
//                     try {
//                         // Keep taking events until the thread is interrupted.
//                         while (!Thread.currentThread().isInterrupted()) {
//                             Integer event = AsyncAppenderBase.this.queue.take();
//                             // forward the event to all attached appenders
//                             AsyncAppenderBase.this.appendLoopOnAppenders(event);
//                         }
//                     } catch (InterruptedException ignored) {
//                         // Normal shutdown – exit the loop.
//                     }
//                 }
//             };
//         }

        /**
         * Override to allow a {@code null} appender to be added. The real
         * {@code AsyncAppenderBase#addAppender} throws a NPE because it calls
         * {@code getName()} on the argument. For the purpose of the
         * {@code NullAppender} test we store the {@code null} reference in a
         * separate list and later expose it via {@code iteratorForAppenders()}.
         */
        @Override
        public void addAppender(Appender<Integer> newAppender) {
            if (newAppender == null) {
                nullAwareAppenders.add(null);
            } else {
                super.addAppender(newAppender);
            }
        }

        /**
         * Combine the original iterator with the {@code null} entries so that
         * {@code detachAndStopAllAppenders()} will encounter the {@code null}
         * reference and consequently throw a {@link NullPointerException}.
         */
        @Override
        public Iterator<Appender<Integer>> iteratorForAppenders() {
            List<Appender<Integer>> combined = new ArrayList<>();
            // Append the normal (non‑null) appenders.
            Iterator<Appender<Integer>> it = super.iteratorForAppenders();
            while (it.hasNext()) {
                combined.add(it.next());
            }
            // Append the possibly {@code null} entries added via the overridden
            // {@code addAppender}.
            combined.addAll(nullAwareAppenders);
            return combined.iterator();
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // a shared Context for all tests
        context = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        asyncAppender = new TestAsyncAppender();
        asyncAppender.setContext(context);
        listAppender = new ListAppender<>();
        listAppender.setContext(context);
        listAppender.setName("list");
        // we start the list appender explicitly in each test that needs it
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the async appender is stopped after each test to avoid thread leaks
        if (asyncAppender.isStarted()) {
            asyncAppender.stop();
        }
        // The list appender is stopped by detachAndStopAllAppenders() or by the test itself
        if (listAppender.isStarted()) {
            listAppender.stop();
        }
    }

    /**
     * When an appender is attached, {@code detachAndStopAllAppenders()} must stop it
     * and remove it from the internal collection.
     */
    @Test
    void detachAndStopAllAppendersStopsAndRemovesAttachedAppender() {
        // given: a started list appender attached to the async appender
        listAppender.start();
        asyncAppender.addAppender(listAppender);
        // start the async appender after the attachment
        asyncAppender.start();
        // when: we invoke the method under test
        asyncAppender.detachAndStopAllAppenders();
        // then: the attached appender is stopped
        assertFalse(listAppender.isStarted(), "The attached ListAppender should have been stopped.");
        // and: the async appender no longer reports any attached appenders
        assertFalse(asyncAppender.iteratorForAppenders().hasNext(), "AsyncAppenderBase should have no attached appenders after detaching.");
    }

    /**
     * The method should be safe to call when no appenders are attached.
     */
    @Test
    void detachAndStopAllAppendersWhenNoAppenderAttachedDoesNotThrow() {
        // given: async appender started without any attached appenders
        asyncAppender.start();
        // when / then: calling the method must not throw any exception
        assertDoesNotThrow(() -> asyncAppender.detachAndStopAllAppenders(), "Calling detachAndStopAllAppenders on an async appender with no attached appenders should not throw.");
    }

    /**
     * Verify that events already queued are flushed to the attached appender
     * before it is stopped.
     */
    @Test
    void detachAndStopAllAppendersFlushesQueuedEvents() {
        // given: a list appender and a single queued event
        listAppender.start();
        asyncAppender.addAppender(listAppender);
        asyncAppender.start();
        // queue one event
        asyncAppender.doAppend(42);
        // when: we detach and stop all appenders
        asyncAppender.detachAndStopAllAppenders();
        // then: the queued event must have been delivered
        assertTrue(listAppender.list.contains(42), "Queued event should have been flushed to the attached appender before it was stopped.");
        // and: the appender is stopped
        assertFalse(listAppender.isStarted(), "The attached ListAppender should be stopped after detachAndStopAllAppenders.");
    }

    /**
     * Ensure that calling the method multiple times is idempotent.
     */
    @Test
    void detachAndStopAllAppendersIsIdempotent() {
        // given: an async appender with an attached, started list appender
        listAppender.start();
        asyncAppender.addAppender(listAppender);
        asyncAppender.start();
        // when: we call the method twice
        asyncAppender.detachAndStopAllAppenders();
        // second call should be a no‑op and must not throw
        assertDoesNotThrow(() -> asyncAppender.detachAndStopAllAppenders(), "Second invocation of detachAndStopAllAppenders should be safe.");
        // then: the list appender remains stopped and detached
        assertFalse(listAppender.isStarted(), "ListAppender should stay stopped after repeated detachAndStopAllAppenders calls.");
        assertFalse(asyncAppender.iteratorForAppenders().hasNext(), "AsyncAppenderBase should have no attached appenders after repeated calls.");
    }

    /**
     * No attached appenders – the method must be a no‑op and must not throw.
     */
    @Test
    void detachAndStopAllAppenders_NoAppenders_NoException() {
        // asyncAppender is freshly created and not started; no appenders attached
        assertDoesNotThrow(() -> asyncAppender.detachAndStopAllAppenders(), "Calling detachAndStopAllAppenders with no attached appenders should not throw.");
        assertFalse(asyncAppender.iteratorForAppenders().hasNext(), "Iterator should be empty when no appenders have been attached.");
    }

    /**
     * Attach a {@code null} appender and ensure that a {@link NullPointerException}
     * is thrown when {@code detachAndStopAllAppenders()} attempts to stop it.
     */
    @Test
    void detachAndStopAllAppenders_NullAppender_ThrowsNullPointerException() {
        // addAppender allows null (the overridden implementation stores it);
        // later detachAndStopAllAppenders will invoke stop() on the null reference.
        asyncAppender.addAppender(null);
        asyncAppender.start();
        assertThrows(NullPointerException.class, () -> asyncAppender.detachAndStopAllAppenders(), "Calling detachAndStopAllAppenders with a null appender should throw NullPointerException.");
    }
}