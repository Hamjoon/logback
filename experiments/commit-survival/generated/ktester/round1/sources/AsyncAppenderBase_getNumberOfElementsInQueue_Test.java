package ch.qos.logback.core;

import ch.qos.logback.core.testUtil.DelayingListAppender;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class AsyncAppenderBase_getNumberOfElementsInQueue_Test {

    /**
     * Shared context for all tests
     */
    private static Context context;

    /**
     * Instance under test
     */
    private AsyncAppenderBase<Integer> asyncAppender;

    /**
     * A slow appender that keeps events in the queue long enough for us to inspect it
     */
    private DelayingListAppender<Integer> delayingAppender;

    @BeforeAll
    static void setupBeforeAll() {
        // A fresh ContextBase is sufficient for all tests
        context = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a new AsyncAppenderBase for every test method
        asyncAppender = new AsyncAppenderBase<>();
        asyncAppender.setContext(context);
        // Default configuration – individual tests may override these values
        // avoid blocking when the queue is full
        asyncAppender.setNeverBlock(true);
        // Configure a delaying appender so that queued events are not immediately
        // consumed by the worker thread
        delayingAppender = new DelayingListAppender<>();
        delayingAppender.setContext(context);
        delayingAppender.setName("delayer");
        delayingAppender.start();
        // Wire everything together
        asyncAppender.addAppender(delayingAppender);
        asyncAppender.start();
    }

    @AfterEach
    void teardownAfterEach() {
        // Gracefully stop the async appender and its attached appender
        asyncAppender.stop();
        delayingAppender.stop();
    }

    @Test
    @DisplayName("Queue size is zero immediately after start when no events have been appended")
    void queueSizeIsZeroWhenEmpty() {
        assertEquals(0, asyncAppender.getNumberOfElementsInQueue(), "Expected an empty queue right after start()");
    }

    @Test
    @DisplayName("Queue size reflects the number of enqueued events")
    void queueSizeReflectsAppendedEvents() throws InterruptedException {
        final int events = 5;
        // Append a few events – they will be placed into the internal BlockingQueue
        for (int i = 0; i < events; i++) {
            asyncAppender.doAppend(i);
        }
        // Give the worker thread a tiny chance to run, but the delaying appender
        // will keep the events in the queue long enough for us to inspect it.
        Thread.sleep(50);
        assertEquals(events, asyncAppender.getNumberOfElementsInQueue(), "Queue size should match the number of events that were appended");
    }

    @Test
    @DisplayName("Calling getNumberOfElementsInQueue() before start() throws NPE")
    void throwsNPEWhenNotStarted() {
        AsyncAppenderBase<Integer> notStarted = new AsyncAppenderBase<>();
        notStarted.setContext(context);
        // deliberately do NOT call start()
        assertThrows(NullPointerException.class, notStarted::getNumberOfElementsInQueue, "Expected NPE because the internal BlockingQueue is not initialised before start()");
    }

    @Test
    @DisplayName("Calling getNumberOfElementsInQueue() before start() throws NPE")
    void testGetNumberOfElementsInQueueBeforeStart() {
        AsyncAppenderBase<Integer> notStarted = new AsyncAppenderBase<>();
        notStarted.setContext(context);
        // deliberately do NOT call start()
        assertThrows(NullPointerException.class, notStarted::getNumberOfElementsInQueue, "Expected NPE because the internal BlockingQueue is not initialised before start()");
    }

    @Test
    @DisplayName("Queue size is zero immediately after start when no events have been appended")
    void testGetNumberOfElementsInQueueAfterStartEmpty() {
        assertEquals(0, asyncAppender.getNumberOfElementsInQueue(), "Expected an empty queue right after start()");
    }

    @Test
    @DisplayName("Queue size reflects the number of enqueued events")
    void testGetNumberOfElementsInQueueAfterAppendingEvents() throws InterruptedException {
        final int events = 5;
        // Append a few events – they will be placed into the internal BlockingQueue
        for (int i = 0; i < events; i++) {
            asyncAppender.doAppend(i);
        }
        // Give the worker thread a tiny chance to run; the delaying appender will keep the events.
        Thread.sleep(50);
        assertEquals(events, asyncAppender.getNumberOfElementsInQueue(), "Queue size should match the number of events that were appended");
    }

    @Test
    @DisplayName("When neverBlock=true and the queue is full, extra events are discarded and size stays at the configured limit")
    void testGetNumberOfElementsInQueueNeverBlockQueueFull() throws InterruptedException {
        // Re‑configure the appender for this specific test
        // stop the instance created in @BeforeEach
        asyncAppender.stop();
        asyncAppender = new AsyncAppenderBase<>();
        asyncAppender.setContext(context);
        // very small queue
        asyncAppender.setQueueSize(3);
        // discard when full instead of blocking
        asyncAppender.setNeverBlock(true);
        asyncAppender.addAppender(delayingAppender);
        asyncAppender.start();
        // Append three events – queue becomes full
        asyncAppender.doAppend(1);
        asyncAppender.doAppend(2);
        asyncAppender.doAppend(3);
        // Append two more events – they should be discarded because neverBlock=true
        asyncAppender.doAppend(4);
        asyncAppender.doAppend(5);
        // Small pause to let the async thread attempt the puts
        Thread.sleep(50);
        assertEquals(3, asyncAppender.getNumberOfElementsInQueue(), "Queue size must stay at the configured limit (3) when neverBlock=true and overflow occurs");
    }

    @Test
    @DisplayName("After stop() the internal queue is cleared and size becomes zero")
    void testGetNumberOfElementsInQueueAfterStop() throws InterruptedException {
        // Append a few events first
        asyncAppender.doAppend(10);
        asyncAppender.doAppend(20);
        // ensure they are enqueued
        Thread.sleep(50);
        // Verify that the queue is not empty before stopping
        assertTrue(asyncAppender.getNumberOfElementsInQueue() > 0, "Pre‑condition: queue should contain elements before stop()");
        // Stop the async appender – implementation clears the queue
        asyncAppender.stop();
        // The queue should now be empty
        assertEquals(0, asyncAppender.getNumberOfElementsInQueue(), "Queue size must be zero after stop() clears the internal BlockingQueue");
    }
}
