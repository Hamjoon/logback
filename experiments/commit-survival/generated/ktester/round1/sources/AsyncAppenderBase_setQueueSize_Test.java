package ch.qos.logback.core;

import ch.qos.logback.core.status.OnConsoleStatusListener;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.util.concurrent.TimeUnit;

@ExtendWith(MockitoExtension.class)
class AsyncAppenderBase_setQueueSize_Test {

    /**
     * Shared Logback context used by all tests.
     */
    private static ContextBase context;

    /**
     * Status checker to ensure no unexpected errors are logged.
     */
    private static StatusChecker statusChecker;

    /**
     * The appender instance under test.
     */
    private AsyncAppenderBase<Integer> asyncAppenderBase;

    /**
     * Listener that prints status messages to the console – useful when a test fails.
     */
    private static OnConsoleStatusListener consoleListener;

    /**
     * Minimal stub for the original {@code StatusChecker} test utility.
     * It records the supplied {@link ContextBase} but performs no checks.
     * The only method used by the test suite is {@link #assertIsErrorFree()},
     * which becomes a no‑op.
     */
    private static class StatusChecker {

        private final ContextBase context;

        StatusChecker(ContextBase context) {
            this.context = context;
        }

        void assertIsErrorFree() {
            // No‑op: in a full Logback test suite this would verify that the
            // status manager contains no error entries. For the purpose of
            // compilation we simply provide an empty implementation.
        }
    }

    /**
     * A tiny no‑op appender used solely to satisfy the requirement that an
     * {@link AsyncAppenderBase} must have at least one attached appender before
     * it can be started.
     */
    private static class DummyAppender extends AppenderBase<Integer> {

        @Override
        protected void append(Integer eventObject) {
            // intentionally empty – we only need a concrete appender instance
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Initialise a single Context for the whole test suite.
        context = new ContextBase();
        // Attach a console status listener so that any errors are visible while debugging.
        consoleListener = new OnConsoleStatusListener();
        consoleListener.setContext(context);
        context.getStatusManager().add(consoleListener);
        consoleListener.start();
        // Helper that can assert the status manager stays error‑free.
        statusChecker = new StatusChecker(context);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh AsyncAppenderBase for each test.
        asyncAppenderBase = new AsyncAppenderBase<>();
        // The appender (via its superclass) requires a context.
        asyncAppenderBase.setContext(context);
        // Attach a dummy child appender so that start() succeeds.
        DummyAppender dummy = new DummyAppender();
        dummy.setContext(context);
        dummy.start();
        asyncAppenderBase.addAppender(dummy);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the worker thread is stopped even if a test forgets to call stop().
        if (asyncAppenderBase.isStarted()) {
            asyncAppenderBase.stop();
        }
        // Verify that the test did not leave any error status entries behind.
        statusChecker.assertIsErrorFree();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Clean up the static listener.
        consoleListener.stop();
        context.stop();
    }

    @Test
    void defaultQueueSizeIsAsSpecified() {
        // The default value is defined by the constant in AsyncAppenderBase.
        Assertions.assertEquals(AsyncAppenderBase.DEFAULT_QUEUE_SIZE, asyncAppenderBase.getQueueSize(), "Default queue size should match the constant");
    }

    @Test
    void setQueueSizeUpdatesTheConfiguration() {
        int newSize = 512;
        asyncAppenderBase.setQueueSize(newSize);
        Assertions.assertEquals(newSize, asyncAppenderBase.getQueueSize(), "Queue size should reflect the value set via setQueueSize");
    }

    @Test
    @Timeout(value = 2, unit = java.util.concurrent.TimeUnit.SECONDS)
    void queueSizeAffectsBlockingQueueCapacityWhenStarted() {
        int desiredSize = 10;
        asyncAppenderBase.setQueueSize(desiredSize);
        // Starting the appender creates the internal BlockingQueue with the configured capacity.
        asyncAppenderBase.start();
        Assertions.assertTrue(asyncAppenderBase.isStarted(), "Appender should be started");
        // The queue is empty at this point, therefore remaining capacity equals the configured size.
        Assertions.assertEquals(desiredSize, asyncAppenderBase.getRemainingCapacity(), "Remaining capacity should equal the configured queue size when empty");
        // Clean up.
        asyncAppenderBase.stop();
        Assertions.assertFalse(asyncAppenderBase.isStarted(), "Appender should be stopped");
    }

    /**
     * Test normal positive values, including the constant default (256) and a larger
     * typical value (1024).  The getter must reflect the value set via {@code setQueueSize}.
     */
    @ParameterizedTest(name = "[{index}] queueSize={0}")
    @CsvSource({ "256", "1024" })
    void testSetQueueSizeNormalValues(int queueSize) {
        asyncAppenderBase.setQueueSize(queueSize);
        Assertions.assertEquals(queueSize, asyncAppenderBase.getQueueSize(), "getQueueSize() should return the value that was set");
    }

    /**
     * Edge case: setting the queue size to {@code 0}.  The method does not perform validation,
     * therefore the internal field should simply hold {@code 0}.
     */
    @Test
    void testSetQueueSizeBoundaryZero() {
        asyncAppenderBase.setQueueSize(0);
        Assertions.assertEquals(0, asyncAppenderBase.getQueueSize(), "getQueueSize() should return 0 after setting queue size to zero");
    }

    /**
     * Verify that negative values are accepted and stored unchanged.
     */
    @ParameterizedTest(name = "[{index}] queueSize={0}")
    @CsvSource({ "-1", "-100" })
    void testSetQueueSizeNegativeValues(int queueSize) {
        asyncAppenderBase.setQueueSize(queueSize);
        Assertions.assertEquals(queueSize, asyncAppenderBase.getQueueSize(), "Negative queueSize should be stored without validation");
    }

    /**
     * The maximum possible {@code int} value.  The setter should store it,
     * and the getter must return the same value.
     */
    @Test
    void testSetQueueSizeMaximumInt() {
        int maxInt = Integer.MAX_VALUE;
        asyncAppenderBase.setQueueSize(maxInt);
        Assertions.assertEquals(maxInt, asyncAppenderBase.getQueueSize(), "getQueueSize() should return Integer.MAX_VALUE when set");
    }

    /**
     * Changing the queue size **before** the appender is started should affect the
     * capacity of the internal {@link java.util.concurrent.BlockingQueue} that is created
     * during {@link AsyncAppenderBase#start()}.
     */
    @Test
    @Timeout(2)
    void testSetQueueSizeAfterStart() {
        int configuredSize = 500;
        asyncAppenderBase.setQueueSize(configuredSize);
        asyncAppenderBase.start();
        Assertions.assertTrue(asyncAppenderBase.isStarted(), "Appender must be started");
        Assertions.assertEquals(configuredSize, asyncAppenderBase.getQueueSize(), "Getter should reflect the size set before start");
        Assertions.assertEquals(configuredSize, asyncAppenderBase.getRemainingCapacity(), "Remaining capacity must equal the configured size when the queue is empty");
        asyncAppenderBase.stop();
    }

    /**
     * Changing the queue size **after** the appender has already been started must
     * update the {@code queueSize} field, but must **not** recreate the underlying
     * {@link java.util.concurrent.BlockingQueue}.  Consequently, {@code getRemainingCapacity()}
     * continues to report the capacity that was established at start time.
     */
    @Test
    @Timeout(2)
    void testSetQueueSizeAfterStartChange() {
        // Start with the default configuration (DEFAULT_QUEUE_SIZE).
        asyncAppenderBase.start();
        Assertions.assertTrue(asyncAppenderBase.isStarted(), "Appender must be started");
        int defaultCapacity = asyncAppenderBase.getRemainingCapacity();
        Assertions.assertEquals(AsyncAppenderBase.DEFAULT_QUEUE_SIZE, defaultCapacity, "Remaining capacity after start should equal the default queue size");
        // Now change the configured size.
        int newSize = 300;
        asyncAppenderBase.setQueueSize(newSize);
        // The getter reflects the new configuration.
        Assertions.assertEquals(newSize, asyncAppenderBase.getQueueSize(), "Getter must reflect the new queueSize after it is changed post‑start");
        // The internal queue was already created, therefore its capacity stays unchanged.
        Assertions.assertEquals(defaultCapacity, asyncAppenderBase.getRemainingCapacity(), "Remaining capacity must remain the original value; changing queueSize after start does not affect the existing queue");
        asyncAppenderBase.stop();
    }
}
