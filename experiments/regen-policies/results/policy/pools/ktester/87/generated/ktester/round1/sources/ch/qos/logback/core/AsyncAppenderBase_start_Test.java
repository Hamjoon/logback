package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.helpers.NOPAppender;
import ch.qos.logback.core.read.ListAppender;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import java.lang.reflect.Field;
import java.util.concurrent.BlockingQueue;
// corrected import
// import ch.qos.logback.core.status.StatusChecker;

// corrected import
@ExtendWith(MockitoExtension.class)
class AsyncAppenderBase_start_Test {

    /* --------------------------------------------------------------------- */
    static Context context;

    static OnConsoleStatusListener consoleListener;

//     static StatusChecker statusChecker;

    AsyncAppenderBase<Integer> asyncAppenderBase;

    ListAppender<Integer> listAppender;

    /* --------------------------------------------------------------------- */
    @BeforeAll
    static void setupBeforeAll() {
        // a single Context is enough for all tests; it also holds the
        // StatusManager that we use to verify error messages.
        context = new ContextBase();
        consoleListener = new OnConsoleStatusListener();
        consoleListener.setContext(context);
        context.getStatusManager().add(consoleListener);
        consoleListener.start();
//         statusChecker = new StatusChecker(context);
    }

    @BeforeEach
    void setupBeforeEach() {
        // fresh AsyncAppenderBase for each test
        asyncAppenderBase = new AsyncAppenderBase<>();
        // a simple ListAppender that records events; it will be attached to the
        // async appender in the tests that need a real appender.
        listAppender = new ListAppender<>();
        listAppender.setContext(context);
        listAppender.setName("list");
        listAppender.start();
        // give the async appender a name – the worker thread uses it.
        asyncAppenderBase.setContext(context);
        asyncAppenderBase.setName("testAsync");
    }

    @AfterEach
    void teardownAfterEach() {
        // stop the async appender if it was started; this also stops the worker
        // thread and flushes the queue.
        if (asyncAppenderBase.isStarted()) {
            asyncAppenderBase.stop();
        }
        // stop the list appender – it is safe to call stop even if it was never
        // started.
        listAppender.stop();
        // clear any status messages that may interfere with the next test.
        statusChecker.clear();
    }

    @AfterAll
    static void teardownAfterAll() {
        // clean up the static context
        consoleListener.stop();
        // now available on ContextBase
//         context.stop();
    }

    @Test
    void startDoesNotProceedWhenNoAppenderIsAttached() {
        // GIVEN – no appender has been added (the default state)
        // WHEN
        asyncAppenderBase.start();
        // THEN
        assertFalse(asyncAppenderBase.isStarted(), "AsyncAppenderBase should not be started when no appenders are attached");
        // an error message must have been recorded
        statusChecker.assertContainsMatch("No attached appenders found\\.");
    }

    @Test
    void startDoesNotProceedWhenQueueSizeIsInvalid() {
        // GIVEN
        // invalid size
        asyncAppenderBase.setQueueSize(0);
        asyncAppenderBase.addAppender(listAppender);
        // WHEN
        asyncAppenderBase.start();
        // THEN
        assertFalse(asyncAppenderBase.isStarted(), "AsyncAppenderBase should not be started with an invalid queue size");
        statusChecker.assertContainsMatch("Invalid queue size \\[0\\]");
    }

    @Test
    void startInitialisesQueueAndWorkerAndMarksStarted() {
        // GIVEN
        asyncAppenderBase.addAppender(listAppender);
        // default 256
        int expectedQueueSize = asyncAppenderBase.getQueueSize();
        int expectedDiscardingThreshold = expectedQueueSize / 5;
        // WHEN
        asyncAppenderBase.start();
        // THEN
        assertTrue(asyncAppenderBase.isStarted(), "AsyncAppenderBase must be started");
        // the queue must have been created – we can infer this via the public API
        assertEquals(expectedQueueSize, asyncAppenderBase.getQueueSize(), "Queue size must match the configured value");
        assertEquals(expectedDiscardingThreshold, asyncAppenderBase.getDiscardingThreshold(), "Discarding threshold should default to queueSize/5");
        // the worker thread must be alive, daemon and correctly named
        // package‑private, accessible in same package
        Thread worker = asyncAppenderBase.worker;
        assertNotNull(worker, "Worker thread reference must not be null");
        assertTrue(worker.isAlive(), "Worker thread should be alive after start()");
        assertTrue(worker.isDaemon(), "Worker thread must be a daemon thread");
        assertTrue(worker.getName().contains(asyncAppenderBase.getName()), "Worker thread name should contain the appender name");
    }

    @Test
    void startIsIdempotent() {
        // GIVEN
        asyncAppenderBase.addAppender(listAppender);
        asyncAppenderBase.start();
        Thread firstWorker = asyncAppenderBase.worker;
        // WHEN – invoke start a second time
        asyncAppenderBase.start();
        // THEN – no exception, still started, same worker thread instance
        assertTrue(asyncAppenderBase.isStarted(), "AsyncAppenderBase must remain started");
        assertSame(firstWorker, asyncAppenderBase.worker, "Idempotent start must not replace the existing worker thread");
    }

    @Test
    void startRespectsNeverBlockFlag() {
        // GIVEN
        asyncAppenderBase.setNeverBlock(true);
        asyncAppenderBase.addAppender(listAppender);
        // WHEN
        asyncAppenderBase.start();
        // THEN – the flag is stored and can be retrieved via the public getter
        assertTrue(asyncAppenderBase.isNeverBlock(), "Never‑block flag must be retained after start()");
    }

    @Test
    void startWhenAlreadyStartedDoesNothingAdditional() throws Exception {
        // GIVEN – start once successfully
        asyncAppenderBase.addAppender(listAppender);
        asyncAppenderBase.start();
        // Capture internal state after first start
        Thread firstWorker = asyncAppenderBase.worker;
        BlockingQueue<Integer> firstQueue = getBlockingQueue(asyncAppenderBase);
        int statusCountBefore = statusChecker.getStatusList().size();
        // WHEN – invoke start again
        asyncAppenderBase.start();
        // THEN – method returns immediately, no new queue or worker, no extra logs
        assertTrue(asyncAppenderBase.isStarted(), "Appender must stay started");
        assertSame(firstWorker, asyncAppenderBase.worker, "Worker thread must not be recreated");
        assertSame(firstQueue, getBlockingQueue(asyncAppenderBase), "BlockingQueue must not be recreated");
        assertEquals(statusCountBefore, statusChecker.getStatusList().size(), "No additional status messages should be logged on second start");
    }

    @Test
    void startKeepsUserProvidedDiscardingThreshold() {
        // GIVEN – configure a custom threshold before start
        // user‑defined
        asyncAppenderBase.setDiscardingThreshold(10);
        asyncAppenderBase.addAppender(listAppender);
        // sanity check that the internal field is indeed set
        assertEquals(10, asyncAppenderBase.getDiscardingThreshold(), "Pre‑condition: discardingThreshold must be 10 before start");
        // WHEN
        asyncAppenderBase.start();
        // THEN – the value is preserved, not overwritten by queueSize/5
        assertTrue(asyncAppenderBase.isStarted(), "Appender must be started");
        assertEquals(10, asyncAppenderBase.getDiscardingThreshold(), "Custom discardingThreshold must be retained after start");
    }

    @Test
    void startQueueCapacityVerification() throws Exception {
        // GIVEN – configure a non‑default queue size for easier verification
        asyncAppenderBase.setQueueSize(8);
        asyncAppenderBase.addAppender(listAppender);
        asyncAppenderBase.start();
        // WHEN – retrieve the underlying queue via reflection
        BlockingQueue<Integer> queue = getBlockingQueue(asyncAppenderBase);
        // THEN – queue size matches configuration
        assertEquals(8, asyncAppenderBase.getQueueSize(), "Configured queue size must be reported correctly");
        assertEquals(8, queue.remainingCapacity(), "Remaining capacity should initially equal the queue size");
        // enqueue a single element directly into the queue
        assertTrue(queue.offer(42), "Should be able to offer an element to the queue");
        // verify capacity decreased by one
        assertEquals(7, queue.remainingCapacity(), "Remaining capacity must decrease after enqueuing an element");
    }

    /**
     * Retrieves the private {@code blockingQueue} field from the given
     * {@link AsyncAppenderBase} instance using reflection.
     *
     * @param appender the async appender under test
     * @return the internal {@link BlockingQueue}
     * @throws RuntimeException if reflection fails
     */
    @SuppressWarnings("unchecked")
    private static BlockingQueue<Integer> getBlockingQueue(AsyncAppenderBase<Integer> appender) {
        try {
            Field field = AsyncAppenderBase.class.getDeclaredField("blockingQueue");
            field.setAccessible(true);
            return (BlockingQueue<Integer>) field.get(appender);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException("Unable to access blockingQueue field", e);
        }
    }
}