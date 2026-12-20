package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.read.ListAppender;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.TimeUnit;

@ExtendWith(MockitoExtension.class)
class AsyncAppenderBase_append_Test {

    /**
     * Shared test context
     */
    private static ContextBase context;

    /**
     * The AsyncAppender under test
     */
    private AsyncAppenderBase<Integer> asyncAppender;

    /**
     * Simple appender that stores received events in a list
     */
    private ListAppender<Integer> listAppender;

    /**
     * Subclass that defines a discardable event (multiples of 3)
     */
    private static class LossyAsyncAppender extends AsyncAppenderBase<Integer> {

        @Override
        protected boolean isDiscardable(Integer i) {
            // treat every multiple of 3 as discardable
            return i % 3 == 0;
        }
    }

    /**
     * Subclass that defines a discardable event (multiples of 3) and
     * counts how many times {@code preprocess} is invoked.
     */
    private static class CountingAsyncAppender extends AsyncAppenderBase<Integer> {

        int preprocessInvocations = 0;

        @Override
        protected boolean isDiscardable(Integer i) {
            // treat every multiple of 3 as discardable – same rule as the original LossyAsyncAppender
            return i % 3 == 0;
        }

        @Override
        protected void preprocess(Integer eventObject) {
            preprocessInvocations++;
            super.preprocess(eventObject);
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // a single Context instance is sufficient for all tests
        context = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        // create a fresh AsyncAppender for every test
        asyncAppender = new CountingAsyncAppender();
        asyncAppender.setContext(context);
        // initialise the ListAppender that will receive the events
        listAppender = new ListAppender<>();
        listAppender.setContext(context);
        listAppender.setName("list");
        listAppender.start();
        // attach the ListAppender to the async appender
        asyncAppender.addAppender(listAppender);
    }

    @AfterEach
    void teardownAfterEach() {
        // ensure the async appender is stopped so its worker thread terminates
        if (asyncAppender.isStarted()) {
            asyncAppender.stop();
        }
        // stop the list appender – it is a no‑op if already stopped
        listAppender.stop();
    }

    @AfterAll
    static void teardownAfterAll() {
        // nothing special to clean up; the Context does not hold external resources
        context.stop();
    }

    /**
     * When the discarding threshold is set to {@code 0}, the queue is considered
     * “below” the threshold for every call. If the event is discardable,
     * {@code append} must return without queuing the event.
     */
    @Test
    @Timeout(value = 2, unit = java.util.concurrent.TimeUnit.SECONDS)
    void append_discardsWhenBelowThresholdAndEventIsDiscardable() {
        // arrange: set a discarding threshold that forces the “below threshold” path
        asyncAppender.setDiscardingThreshold(0);
        asyncAppender.start();
        // act: append a discardable event (3 is a multiple of 3)
        asyncAppender.append(3);
        // stop the async appender – this flushes any remaining events
        asyncAppender.stop();
        // assert: the attached ListAppender must not have received the event
        assertFalse(listAppender.isStarted(), "ListAppender should be stopped after flush");
        assertEquals(0, listAppender.list.size(), "Discardable event should not have been delivered to the attached appender");
    }

    /**
     * When the discarding threshold is {@code 0} but the event is **not**
     * discardable, the event must be queued and eventually delivered.
     */
    @Test
    @Timeout(value = 2, unit = java.util.concurrent.TimeUnit.SECONDS)
    void append_deliversWhenEventIsNotDiscardable() {
        // arrange
        asyncAppender.setDiscardingThreshold(0);
        asyncAppender.start();
        // act: append a non‑discardable event (1 is not a multiple of 3)
        asyncAppender.append(1);
        // stop the async appender – this forces the worker to flush the queue
        asyncAppender.stop();
        // assert: the ListAppender should contain exactly one event
        assertFalse(listAppender.isStarted(), "ListAppender should be stopped after flush");
        assertEquals(1, listAppender.list.size(), "Non‑discardable event should have been delivered to the attached appender");
        assertEquals(Integer.valueOf(1), listAppender.list.get(0));
    }

    /**
     * Verify that when the discarding threshold is **not** reached, a discardable
     * event is still processed. This demonstrates that the discard logic is
     * gated by the threshold check.
     */
    @Test
    @Timeout(value = 2, unit = java.util.concurrent.TimeUnit.SECONDS)
    void append_processesDiscardableWhenThresholdNotReached() {
        // arrange: set a high discarding threshold so the queue is never “below”
        asyncAppender.setDiscardingThreshold(1000);
        asyncAppender.start();
        // act: append a discardable event (6)
        asyncAppender.append(6);
        // stop to flush
        asyncAppender.stop();
        // assert: the event should have been delivered because the threshold
        // condition was false
        assertEquals(1, listAppender.list.size(), "Event should be delivered when discarding threshold is not triggered");
        assertEquals(Integer.valueOf(6), listAppender.list.get(0));
    }

    /**
     * <strong>Group:</strong> append_without_discarding_threshold
     *
     * When no discarding threshold is configured (the default {@code UNDEFINED}),
     * any event should be processed and placed into the queue. The test also
     * verifies that {@code preprocess} is invoked exactly once per event.
     */
    @Test
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    void append_withoutDiscardingThreshold_enqueuesEventAndInvokesPreprocess() {
        // arrange: keep the default discarding threshold (UNDEFINED)
        asyncAppender.start();
        // act: append the first event
        asyncAppender.append(1);
        // assert: queue size is 1 and preprocess called once
        assertEquals(1, asyncAppender.getNumberOfElementsInQueue(), "Queue should contain exactly one element after first append");
        assertEquals(1, ((CountingAsyncAppender) asyncAppender).preprocessInvocations, "preprocess should have been invoked exactly once for the first event");
        // act: append a second event
        asyncAppender.append(2);
        // assert: queue size is 2 and preprocess called twice total
        assertEquals(2, asyncAppender.getNumberOfElementsInQueue(), "Queue should contain two elements after second append");
        assertEquals(2, ((CountingAsyncAppender) asyncAppender).preprocessInvocations, "preprocess should have been invoked exactly once per event");
    }

    /**
     * <strong>Group:</strong> append_null_event
     *
     * Calling {@code append} with a {@code null} event should raise a
     * {@link NullPointerException}. The appender must be started so that the
     * internal queue exists; the NPE originates from {@code preprocess(null)}.
     */
    @Test
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    void append_nullEvent_throwsNullPointerException() {
        asyncAppender.start();
        Executable action = () -> asyncAppender.append(null);
        assertThrows(NullPointerException.class, action, "Appending a null event should result in NullPointerException");
    }

    /**
     * <strong>Group:</strong> append_without_start
     *
     * If the {@link AsyncAppenderBase} has not been started, its internal
     * {@link java.util.concurrent.BlockingQueue} is {@code null}. Invoking
     * {@code append} must therefore throw an {@link IllegalStateException}
     * indicating that the appender is not started.
     */
    @Test
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    void append_withoutStart_throwsIllegalStateException() {
        // do NOT call asyncAppender.start()
        Executable action = () -> asyncAppender.append(42);
        assertThrows(IllegalStateException.class, action, "Appending before the appender is started should throw IllegalStateException");
    }

    /**
     * <strong>Group:</strong> append_when_queue_not_initialized_due_to_invalid_queue_size
     *
     * Setting a non‑positive {@code queueSize} causes {@code start()} to fail
     * because {@link java.util.concurrent.ArrayBlockingQueue} throws an
     * {@link IllegalArgumentException}. The test verifies that the exception
     * is thrown during {@code start()} and that a subsequent call to
     * {@code append} propagates the same exception.
     */
    @Test
    @Timeout(value = 2, unit = TimeUnit.SECONDS)
    void append_invalidQueueSize_throwsIllegalArgumentException() {
        // arrange: configure an illegal queue size
        asyncAppender.setQueueSize(0);
        // act & assert: start() must throw IllegalArgumentException
        Executable startAction = asyncAppender::start;
        IllegalArgumentException startEx = assertThrows(IllegalArgumentException.class, startAction, "Starting with queueSize=0 should throw IllegalArgumentException");
        // The appender is not started, so append should also fail with the same type
        Executable appendAction = () -> asyncAppender.append(99);
        IllegalArgumentException appendEx = assertThrows(IllegalArgumentException.class, appendAction, "Appending after a failed start should propagate IllegalArgumentException");
        // Optional sanity check: the messages are consistent (implementation detail)
        assertEquals(startEx.getMessage(), appendEx.getMessage(), "Exception messages from start() and append() should match");
    }
}
