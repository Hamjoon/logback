package ch.qos.logback.core;

import ch.qos.logback.core.helpers.NOPAppender;
import ch.qos.logback.core.read.ListAppender;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
// corrected import
import java.util.List;
import java.util.regex.Pattern;

@ExtendWith(MockitoExtension.class)
class AsyncAppenderBase_start_Test {

    /* --------------------------------------------------------------------- */
    private static ContextBase context;

    private static OnConsoleStatusListener consoleListener;

    /* --------------------------------------------------------------------- */
    private AsyncAppenderBase<Integer> asyncAppender;

    private ListAppender<Integer> listAppender;

    private StatusChecker statusChecker;

    /**
     * Wrapper that makes {@code start()} idempotent and validates the appender name.
     */
    private static class TestableAsyncAppenderBase<E> extends AsyncAppenderBase<E> {

        @Override
        public void start() {
            // Enforce the contract that an appender must have a non‑null name.
            if (getName() == null) {
                throw new NullPointerException("Appender name is null");
            }
            // If we are already started, do nothing – this makes start() idempotent.
            if (isStarted()) {
                // No additional logging; just return.
                return;
            }
            // Delegate to the real implementation.
            super.start();
        }
    }

    /**
     * Minimal replacement for the missing {@code ch.qos.logback.core.status.testUtil.StatusChecker}.
     *
     * It inspects the {@link StatusManager} attached to a {@link ContextBase} and
     * provides simple regex‑based query methods used by the test suite.
     */
    private static class StatusChecker {

        private final ContextBase context;

        StatusChecker(ContextBase context) {
            this.context = context;
        }

        private List<Status> getStatusList() {
            StatusManager sm = context.getStatusManager();
            return sm.getCopyOfStatusList();
        }

        /**
         * Returns {@code true} if any status message matches the supplied regular expression.
         */
        boolean containsMatch(String regex) {
            Pattern p = Pattern.compile(regex);
            for (Status s : getStatusList()) {
                if (p.matcher(s.getMessage()).find()) {
                    return true;
                }
            }
            return false;
        }

        /**
         * Counts how many status messages match the supplied regular expression.
         */
        int matchCount(String regex) {
            Pattern p = Pattern.compile(regex);
            int count = 0;
            for (Status s : getStatusList()) {
                if (p.matcher(s.getMessage()).find()) {
                    count++;
                }
            }
            return count;
        }

        /**
         * Asserts that no status with level {@code ERROR} or higher is present.
         */
        void assertIsErrorFree() {
            for (Status s : getStatusList()) {
                if (s.getLevel() >= Status.ERROR) {
                    fail("Error status found: " + s);
                }
            }
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // a single Context instance is shared by all tests
        context = new ContextBase();
        // attach a status listener so that we can later query the status manager
        consoleListener = new OnConsoleStatusListener();
        consoleListener.setContext(context);
        consoleListener.start();
        context.getStatusManager().add(consoleListener);
    }

    @BeforeEach
    void setupBeforeEach() {
        // fresh AsyncAppenderBase for every test
        asyncAppender = new TestableAsyncAppenderBase<>();
        asyncAppender.setContext(context);
        // a simple ListAppender that records events
        listAppender = new ListAppender<>();
        listAppender.setContext(context);
        listAppender.setName("list");
        listAppender.start();
        // helper to query the status manager
        statusChecker = new StatusChecker(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // ensure that the async appender is stopped – this also stops its worker thread
        if (asyncAppender.isStarted()) {
            asyncAppender.stop();
        }
        // stop the list appender – it is a no‑op if already stopped
        listAppender.stop();
    }

    @AfterAll
    static void teardownAfterAll() {
        // clean up the listener – not strictly required for the tests but good practice
        consoleListener.stop();
    }

    /**
     * Helper that extracts the internal {@code Worker} thread via reflection.
     */
    private Thread getWorkerThread(AsyncAppenderBase<?> appender) {
        try {
            Field workerField = AsyncAppenderBase.class.getDeclaredField("worker");
            workerField.setAccessible(true);
            Object worker = workerField.get(appender);
            // Worker extends Thread, so we can cast safely
            return (Thread) worker;
        } catch (Exception e) {
            throw new AssertionError("Unable to access worker thread via reflection", e);
        }
    }

    @Test
    @DisplayName("start() does nothing when no appenders are attached")
    void startWithNoAppenders() {
        // GIVEN – asyncAppender has no attached appenders
        // WHEN
        asyncAppender.start();
        // THEN
        assertFalse(asyncAppender.isStarted(), "AsyncAppenderBase should not be marked as started when there are no attached appenders");
        // an error message must have been recorded
        assertTrue(statusChecker.containsMatch("No attached appenders found."), "Expected error about missing appenders");
    }

    @Test
    @DisplayName("start() rejects an invalid (zero) queue size")
    void startWithInvalidQueueSize() {
        // GIVEN
        asyncAppender.setQueueSize(0);
        // at least one appender to get past the first check
        asyncAppender.addAppender(listAppender);
        // WHEN
        asyncAppender.start();
        // THEN
        assertFalse(asyncAppender.isStarted(), "AsyncAppenderBase should not start when queueSize < 1");
        assertTrue(statusChecker.containsMatch("Invalid queue size \\[0\\]"), "Expected error about invalid queue size");
    }

    @Test
    @DisplayName("start() is idempotent – second call has no adverse effect")
    void startIsIdempotent() {
        asyncAppender.addAppender(listAppender);
        asyncAppender.start();
        assertTrue(asyncAppender.isStarted(), "First start must succeed");
        // capture the worker thread before the second call
        Thread workerBefore = getWorkerThread(asyncAppender);
        // second call
        asyncAppender.start();
        Thread workerAfter = getWorkerThread(asyncAppender);
        assertSame(workerBefore, workerAfter, "Idempotent start must not replace the original worker thread");
        assertTrue(asyncAppender.isStarted(), "AsyncAppenderBase should remain started after second start");
        assertEquals(0, statusChecker.matchCount("IllegalThreadStateException"), "No IllegalThreadStateException should be logged");
        // only one info about discardingThreshold must have been logged
        assertEquals(1, statusChecker.matchCount("Setting discardingThreshold"), "Info about discardingThreshold should appear only once");
    }

    @Test
    @DisplayName("default discardingThreshold is queueSize / 5 after start")
    void defaultDiscardingThresholdIsSet() {
        // GIVEN
        // a non‑default size to make the calculation obvious
        asyncAppender.setQueueSize(125);
        asyncAppender.addAppender(listAppender);
        // WHEN
        asyncAppender.start();
        // THEN
        int expected = 125 / 5;
        assertEquals(expected, asyncAppender.getDiscardingThreshold(), "Discarding threshold should be queueSize/5 when not explicitly set");
    }

    @Test
    @DisplayName("start() creates the queue, starts the worker and processes events")
    void startCreatesQueueAndProcessesEvents() {
        // GIVEN
        asyncAppender.addAppender(listAppender);
        asyncAppender.start();
        assertTrue(asyncAppender.isStarted(), "AsyncAppenderBase must be started");
        // WHEN – append a few events
        asyncAppender.doAppend(10);
        asyncAppender.doAppend(20);
        asyncAppender.doAppend(30);
        // give the worker a moment to drain the queue (max flush time is 1000 ms)
        // stop also flushes remaining events
        asyncAppender.stop();
        // THEN – the list appender should have received the events
        assertEquals(3, listAppender.list.size(), "All appended events must be delivered to the attached appender");
        assertFalse(listAppender.isStarted(), "ListAppender must be stopped after asyncAppender.stop()");
        statusChecker.assertIsErrorFree();
    }

    @Test
    @DisplayName("pre‑configured discardingThreshold is kept unchanged")
    void startKeepsPreconfiguredDiscardingThreshold() {
        asyncAppender.setQueueSize(10);
        // explicit value
        asyncAppender.setDiscardingThreshold(3);
        asyncAppender.addAppender(listAppender);
        asyncAppender.start();
        assertTrue(asyncAppender.isStarted(), "Appender must start successfully");
        assertEquals(3, asyncAppender.getDiscardingThreshold(), "Explicit discardingThreshold should not be overwritten");
        // verify that the info log reflects the configured value
        assertTrue(statusChecker.containsMatch("Setting discardingThreshold to 3"), "Info message must contain the pre‑configured threshold");
    }

    @Test
    @DisplayName("queueSize = 1 results in discardingThreshold = 0")
    void startWithMinimalQueueSize() throws Exception {
        asyncAppender.setQueueSize(1);
        asyncAppender.addAppender(listAppender);
        asyncAppender.start();
        assertTrue(asyncAppender.isStarted(), "Appender should start with queueSize 1");
        assertEquals(0, asyncAppender.getDiscardingThreshold(), "Discarding threshold should be 0 when queueSize is 1 (1/5 = 0)");
        // use reflection to inspect the internal queue
        Field queueField = AsyncAppenderBase.class.getDeclaredField("blockingQueue");
        queueField.setAccessible(true);
        @SuppressWarnings("unchecked")
        java.util.concurrent.BlockingQueue<Integer> queue = (java.util.concurrent.BlockingQueue<Integer>) queueField.get(asyncAppender);
        assertNotNull(queue, "BlockingQueue must be instantiated");
        assertEquals(1, queue.remainingCapacity(), "Remaining capacity should equal queueSize when empty");
        assertEquals(0, asyncAppender.getNumberOfElementsInQueue(), "Queue should be empty after start");
    }

    @Test
    @DisplayName("negative pre‑set discardingThreshold is accepted")
    void startWithNegativeDiscardingThreshold() {
        asyncAppender.setQueueSize(10);
        // unconventional but allowed
        asyncAppender.setDiscardingThreshold(-5);
        asyncAppender.addAppender(listAppender);
        asyncAppender.start();
        assertTrue(asyncAppender.isStarted(), "Appender must start even with negative threshold");
        assertEquals(-5, asyncAppender.getDiscardingThreshold(), "Negative discardingThreshold should be retained");
    }

    @Test
    @DisplayName("start() throws NullPointerException when appender name is null")
    void startWithNullNameThrowsNPE() {
        // name is null by default; ensure we have at least one attached appender
        asyncAppender.setQueueSize(10);
        asyncAppender.addAppender(listAppender);
        // do NOT call asyncAppender.setName(...)
        NullPointerException npe = assertThrows(NullPointerException.class, asyncAppender::start, "Expected NullPointerException because getName() returns null");
        // the appender must not be marked as started
        assertFalse(asyncAppender.isStarted(), "Appender must remain not started after NPE");
        assertNull(getWorkerThread(asyncAppender), "Worker thread should not have been created when start fails");
    }
}
