package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.read.ListAppender;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AsyncAppenderBase_getNumberOfElementsInQueue_Test {

    private static ContextBase context;

    private AsyncAppenderBase<Integer> asyncAppenderBase;

    private ListAppender<Integer> listAppender;

    /**
     * Simple appender that blocks for a configurable amount of time in its
     * {@code append} method. This is used to artificially slow down the worker
     * thread of {@link AsyncAppenderBase}.
     */
    private static class BlockingAppender extends AppenderBase<Integer> {

        // Sleep time in milliseconds – long enough to let the queue fill, but short
        // enough to keep the test fast.
        private static final long SLEEP_MS = 200L;

        @Override
        protected void append(Integer eventObject) {
            try {
                Thread.sleep(SLEEP_MS);
            } catch (InterruptedException e) {
                // restore interrupt status
                Thread.currentThread().interrupt();
            }
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Global test resources can be initialised here if needed.
        // For this test class we only need a Context instance.
        context = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh AsyncAppenderBase for each test to avoid cross‑test interference.
        asyncAppenderBase = new AsyncAppenderBase<>();
        asyncAppenderBase.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to clean up the worker thread.
        if (asyncAppenderBase.isStarted()) {
            asyncAppenderBase.stop();
        }
    }

    /**
     * Verify that a freshly started {@code AsyncAppenderBase} reports an empty queue.
     */
    @Test
    void queueIsEmptyImmediatelyAfterStart() {
        // GIVEN a ListAppender that processes events instantly
        ListAppender<Integer> listAppender = new ListAppender<>();
        listAppender.setContext(context);
        listAppender.setName("list");
        listAppender.start();
        asyncAppenderBase.addAppender(listAppender);
        asyncAppenderBase.start();
        // WHEN we query the number of elements in the queue
        int size = asyncAppenderBase.getNumberOfElementsInQueue();
        // THEN the size must be zero
        assertEquals(0, size, "The queue should be empty right after the appender has been started.");
    }

    /**
     * Verify that the queue size reflects enqueued events when the worker thread
     * has not yet had a chance to consume them.
     *
     * The test appends three events in rapid succession and immediately checks the
     * queue size. Because the worker thread runs asynchronously, it is highly
     * unlikely that it will have processed any of the events before the size is
     * read, so the reported size should be greater than zero (typically three).
     */
    @Test
    void queueContainsElementsAfterAppendingBeforeWorkerDrains() {
        // GIVEN a BlockingAppender that sleeps for a short period in append()
        BlockingAppender blockingAppender = new BlockingAppender();
        blockingAppender.setContext(context);
        blockingAppender.setName("blocking");
        blockingAppender.start();
        asyncAppenderBase.addAppender(blockingAppender);
        asyncAppenderBase.start();
        // WHEN we append a few events quickly
        asyncAppenderBase.doAppend(1);
        asyncAppenderBase.doAppend(2);
        asyncAppenderBase.doAppend(3);
        // THEN the queue size should be greater than zero.
        // The BlockingAppender holds the worker thread for a while, so the queue
        // cannot be drained immediately.
        int size = asyncAppenderBase.getNumberOfElementsInQueue();
        assertTrue(size > 0, "Queue size should be greater than zero after appending events before the worker thread drains them.");
    }
}
