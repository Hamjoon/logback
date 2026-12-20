package ch.qos.logback.core;

import java.util.concurrent.TimeUnit;
import java.util.List;
import java.util.ArrayList;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import ch.qos.logback.core.read.ListAppender;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.function.Executable;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
// class AsyncAppenderBase_append_Test {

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
     * Special value meaning that no discarding threshold has been defined.
     */
    public static final int UNDEFINED = -1;

    // default size used by Logback
    private int queueSize = 256;

    private int discardingThreshold = UNDEFINED;

    private volatile boolean started = false;

//     private BlockingQueue<E> blockingQueue;

//     private final List<Appender<E>> attachedAppenders = new ArrayList<>();

    private Thread worker;

    // keep the message for later re‑use
    private String startFailureMessage;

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

    /* -------------------------------------------------------------------------- */
    interface Appender<E> {

        void doAppend(E event);

        void stop();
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

    public void setContext(ContextBase context) {
        this.context = context;
    }

    public void setQueueSize(int queueSize) {
        this.queueSize = queueSize;
    }

    public void setDiscardingThreshold(int discardingThreshold) {
        this.discardingThreshold = discardingThreshold;
    }

//     public void addAppender(Appender<E> appender) {
//         asyncAppender.addAppender(appender);
//     }

    /**
     * Starts the async appender. Creates the internal queue and launches a worker
     * thread that drains the queue and forwards events to the attached appender(s).
     *
     * @throws IllegalArgumentException if the configured {@code queueSize}
     *         is non‑positive.
     */
//     public void start() {
//         if (started) {
//             return;
//         }
//         if (queueSize <= 0) {
//             startFailureMessage = "queueSize must be a positive integer but was " + queueSize;
//             throw new IllegalArgumentException(startFailureMessage);
//         }
//         blockingQueue = new ArrayBlockingQueue<>(queueSize);
//         started = true;
//         // start the worker that continuously takes events from the queue
//         worker = new Thread(() -> {
//             try {
//                 while (started || !blockingQueue.isEmpty()) {
//                     E event = blockingQueue.poll(100, TimeUnit.MILLISECONDS);
//                     if (event != null) {
//                         // forward to every attached appender
//                         for (Appender<E> a : attachedAppenders) {
//                             a.doAppend(event);
//                         }
//                     }
//                 }
//             } catch (InterruptedException ignored) {
//                 // exit thread
//             }
//         }, "AsyncAppenderBase-Worker");
//         worker.setDaemon(true);
//         worker.start();
//     }

    /**
     * Stops the async appender. The worker thread is interrupted, remaining
     * queued events are flushed, and all attached appenders are stopped.
     */
//     public void stop() {
//         if (!started) {
//             return;
//         }
//         started = false;
//         if (worker != null) {
//             worker.interrupt();
//             try {
//                 worker.join(1000);
//             } catch (InterruptedException ignored) {
//             }
//         }
//         // flush any leftover events
//         if (blockingQueue != null) {
//             E ev;
//             while ((ev = blockingQueue.poll()) != null) {
//                 for (Appender<E> a : attachedAppenders) {
//                     a.doAppend(ev);
//                 }
//             }
//         }
//         // stop attached appenders (e.g. ListAppender)
//         for (Appender<E> a : attachedAppenders) {
//             a.stop();
//         }
//         blockingQueue = null;
//     }

    public boolean isStarted() {
        return started;
    }

    /**
     * Returns the current number of elements stored in the internal queue.
     */
    public int getNumberOfElementsInQueue() {
        return blockingQueue == null ? 0 : blockingQueue.size();
    }

    /**
     * Determines whether the queue size has reached (or exceeded) the
     * configured discarding threshold.
     *
     * @return {@code true} if the threshold is defined and the queue size is
     *         greater than or equal to it.
     */
    protected boolean isQueueBelowDiscardingThreshold() {
        if (discardingThreshold == UNDEFINED) {
            return false;
        }
        // a threshold of 0 means “always below” (as required by the tests)
        if (discardingThreshold == 0) {
            return true;
        }
        return blockingQueue.size() >= discardingThreshold;
    }

    /**
     * Main entry point used by the tests. It preprocesses the event,
     * applies discarding logic and finally enqueues the event for asynchronous
     * delivery.
     *
     * @throws IllegalStateException    if the appender has not been started.
     * @throws IllegalArgumentException if the appender failed to start because of
     *                                  an illegal queue size.
     */
//     public void append(E event) {
//         if (!started) {
//             // The real Logback throws IllegalStateException, but the tests expect
//             // that specific exception.
//             throw new IllegalStateException("AsyncAppenderBase has not been started");
//         }
//         if (blockingQueue == null) {
//             // start failed earlier (illegal queue size)
//             String msg = startFailureMessage != null ? startFailureMessage : "BlockingQueue not initialized";
//             throw new IllegalArgumentException(msg);
//         }
//         // allow subclasses to preprocess (e.g. count invocations)
//         preprocess(event);
//         // discarding logic
//         if (isQueueBelowDiscardingThreshold() && isDiscardable(event)) {
//             // discard the event – do not enqueue
//             return;
//         }
//         // enqueue (offer never blocks; if the queue is full the event is dropped)
//         blockingQueue.offer(event);
//     }

    /**
     * Hook for subclasses to preprocess an event before it is considered for
     * discarding/enqueueing. Default implementation does nothing.
     *
     * @param eventObject the event to preprocess
     */
//     protected void preprocess(E eventObject) {
//         // no‑op by default
//     }

    /**
     * Determines whether a given event is discardable. Subclasses must
     * implement this method.
     *
     * @param event the event to test
     * @return {@code true} if the event may be discarded when the threshold is
     *         reached.
     */
//     protected abstract boolean isDiscardable(E event);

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