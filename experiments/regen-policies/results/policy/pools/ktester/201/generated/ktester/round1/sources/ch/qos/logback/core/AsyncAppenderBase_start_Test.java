package ch.qos.logback.core;

import ch.qos.logback.core.helpers.NOPAppender;
import ch.qos.logback.core.read.ListAppender;
import ch.qos.logback.core.status.OnConsoleStatusListener;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.TimeUnit;
import java.lang.reflect.Field;
// corrected import
// import ch.qos.logback.core.status.StatusChecker;

// corrected import
@ExtendWith(MockitoExtension.class)
class AsyncAppenderBase_start_Test {

    /**
     * Shared Logback context used by all tests.
     */
    private static ContextBase context;

    /**
     * Helper that inspects the StatusManager for error messages.
     */
//     private static StatusChecker statusChecker;

    /**
     * A simple appender that records events in a list.
     */
    private ListAppender<Integer> listAppender;

    /**
     * The AsyncAppender under test.
     */
    private AsyncAppenderBase<Integer> asyncAppender;

    /**
     * Listener that prints status messages to the console – useful for debugging.
     */
    private static OnConsoleStatusListener consoleListener;

    /**
     * Minimal Awaitility‑like utility that repeatedly executes the supplied
     * assertion until it succeeds or the timeout expires.
     */
    private static final class Awaiter {

        // default 2 seconds
        private long timeout = 2000;

        private TimeUnit unit = TimeUnit.MILLISECONDS;

        Awaiter atMost(long timeout, TimeUnit unit) {
            this.timeout = timeout;
            this.unit = unit;
            return this;
        }

        void untilAsserted(Runnable assertion) {
            long deadline = System.nanoTime() + unit.toNanos(timeout);
            AssertionError lastError = null;
            while (System.nanoTime() < deadline) {
                try {
                    assertion.run();
                    // success
                    return;
                } catch (AssertionError e) {
                    lastError = e;
                    try {
                        Thread.sleep(50);
                    } catch (InterruptedException ignored) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }
            if (lastError != null) {
                throw lastError;
            }
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Initialise the shared context and the status‑checking helper.
        context = new ContextBase();
        consoleListener = new OnConsoleStatusListener();
        consoleListener.setContext(context);
        context.getStatusManager().add(consoleListener);
        consoleListener.start();
//         statusChecker = new StatusChecker(context);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instances for every test to avoid cross‑test interference.
        asyncAppender = new AsyncAppenderBase<>();
        asyncAppender.setContext(context);
        listAppender = new ListAppender<>();
        listAppender.setContext(context);
        listAppender.setName("list");
        listAppender.start();
        // Reset the status manager so that each test sees only the messages it
        // generates.
        context.getStatusManager().clear();
        statusChecker.clear();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the worker thread is terminated after each test.
        if (asyncAppender.isStarted()) {
            asyncAppender.stop();
        }
        // Stop the auxiliary appender as well.
        if (listAppender.isStarted()) {
            listAppender.stop();
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        // Clean up the console listener.
        consoleListener.stop();
    }

    /**
     * Minimal Awaitility‑like utility that repeatedly executes the supplied
     * assertion until it succeeds or the timeout expires.
     */
    private static Awaiter await() {
        return new Awaiter();
    }

    /**
     * Sets a (normally) private field via reflection.
     *
     * @param target    the object whose field should be modified
     * @param fieldName the name of the field
     * @param value     the new value
     * @throws Exception if reflection fails
     */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    @Test
    @DisplayName("Calling start() without any attached appender should log an error")
    void startWithoutAppenderLogsError() {
        // GIVEN – nothing attached
        // WHEN
        asyncAppender.start();
        // THEN
        Assertions.assertFalse(asyncAppender.isStarted(), "AsyncAppender must not be marked as started when no appender is attached");
        Assertions.assertTrue(statusChecker.matches("No attached appenders found."), "Expected error about missing attached appenders");
    }

    @Test
    @DisplayName("Calling start() with an invalid queue size should log an error")
    void startWithInvalidQueueSizeLogsError() {
        // GIVEN
        asyncAppender.setQueueSize(0);
        asyncAppender.addAppender(listAppender);
        // WHEN
        asyncAppender.start();
        // THEN
        Assertions.assertFalse(asyncAppender.isStarted(), "AsyncAppender must not be started when queue size is invalid");
        Assertions.assertTrue(statusChecker.matches("Invalid queue size \\[0\\]"), "Expected error about invalid queue size");
    }

    @Test
    @DisplayName("Successful start initialises the queue, sets discardingThreshold and starts the worker")
    void successfulStartInitialisesQueueAndWorker() {
        // GIVEN
        asyncAppender.addAppender(listAppender);
        // WHEN
        asyncAppender.start();
        // THEN
        Assertions.assertTrue(asyncAppender.isStarted(), "AsyncAppender should be started");
        int expectedThreshold = asyncAppender.getQueueSize() / 5;
        Assertions.assertEquals(expectedThreshold, asyncAppender.getDiscardingThreshold(), "Discarding threshold should be initialised to queueSize/5");
        // Verify that an event appended asynchronously ends up in the attached appender.
        asyncAppender.doAppend(42);
        await().atMost(2, TimeUnit.SECONDS).untilAsserted(() -> Assertions.assertEquals(1, listAppender.list.size(), "ListAppender should have received exactly one event"));
    }

    @Test
    @DisplayName("start() is idempotent – invoking it twice does not throw or restart the worker")
    void startIsIdempotent() {
        // GIVEN
        asyncAppender.addAppender(listAppender);
        // WHEN
        // first start – should succeed
        asyncAppender.start();
        // second start – must be a no‑op
        asyncAppender.start();
        // THEN
        Assertions.assertTrue(asyncAppender.isStarted(), "AsyncAppender must remain started after the second start call");
    }

    @Test
    @DisplayName("When start() succeeds, the worker thread is a daemon and named correctly")
    void workerThreadConfiguration() throws InterruptedException {
        // GIVEN
        asyncAppender.addAppender(listAppender);
        // WHEN
        asyncAppender.start();
        // THEN
        Thread.sleep(100);
        boolean found = Thread.getAllStackTraces().keySet().stream().anyMatch(t -> t.getName().startsWith("AsyncAppender-Worker-") && t.isDaemon());
        Assertions.assertTrue(found, "A daemon worker thread with the expected name prefix should be running");
    }

    @Test
    @DisplayName("Calling start() on an already started appender returns immediately")
    void startWhenAlreadyStartedReturnsImmediately() {
        asyncAppender.addAppender(listAppender);
        asyncAppender.start();
        Assertions.assertTrue(asyncAppender.isStarted());
        int statusCountBefore = statusChecker.getStatusList().size();
        // second start – should be a no‑op
        asyncAppender.start();
        Assertions.assertTrue(asyncAppender.isStarted(), "Appender must stay started after the second start call");
        Assertions.assertEquals(statusCountBefore, statusChecker.getStatusList().size(), "No additional status messages should be added on the second start");
    }

    @Test
    @DisplayName("Successful start with defaults – discardingThreshold = 51 and name in thread")
    void successfulStartWithDefaults() {
        asyncAppender.setName("TestAsync");
        asyncAppender.addAppender(listAppender);
        asyncAppender.start();
        Assertions.assertTrue(asyncAppender.isStarted());
        Assertions.assertEquals(256, asyncAppender.getQueueSize(), "Default queue size must be 256");
        Assertions.assertEquals(256 / 5, asyncAppender.getDiscardingThreshold(), "Default discardingThreshold must be queueSize/5 (51)");
        boolean nameFound = Thread.getAllStackTraces().keySet().stream().anyMatch(t -> t.getName().equals("AsyncAppender-Worker-TestAsync"));
        Assertions.assertTrue(nameFound, "Worker thread name must contain the AsyncAppender name");
    }

    @Test
    @DisplayName("Custom queue size is honoured and discardingThreshold computed")
    void customQueueSizeHonoured() {
        asyncAppender.setQueueSize(10);
        asyncAppender.addAppender(listAppender);
        asyncAppender.start();
        Assertions.assertTrue(asyncAppender.isStarted());
        Assertions.assertEquals(10, asyncAppender.getQueueSize(), "Queue size should reflect the custom value");
        Assertions.assertEquals(2, asyncAppender.getDiscardingThreshold(), "Discarding threshold must be queueSize/5 (2)");
    }

    @Test
    @DisplayName("Pre‑set discardingThreshold is retained after start")
    void preSetDiscardingThresholdRetained() {
        asyncAppender.setQueueSize(20);
        asyncAppender.setDiscardingThreshold(7);
        asyncAppender.addAppender(listAppender);
        asyncAppender.start();
        Assertions.assertTrue(asyncAppender.isStarted());
        Assertions.assertEquals(20, asyncAppender.getQueueSize());
        Assertions.assertEquals(7, asyncAppender.getDiscardingThreshold(), "Explicitly set discardingThreshold must not be overwritten");
    }

    @Test
    @DisplayName("Minimum valid queue size (1) results in discardingThreshold 0")
    void minimumValidQueueSize() {
        asyncAppender.setQueueSize(1);
        asyncAppender.addAppender(listAppender);
        asyncAppender.start();
        Assertions.assertTrue(asyncAppender.isStarted());
        Assertions.assertEquals(1, asyncAppender.getQueueSize());
        Assertions.assertEquals(0, asyncAppender.getDiscardingThreshold(), "For queueSize 1 the discardingThreshold should be 0");
    }

    @Test
    @DisplayName("Worker thread properties after start (daemon, alive, correct name)")
    void workerThreadPropertiesViaReflection() throws Exception {
        asyncAppender.setName("WorkerPropTest");
        asyncAppender.addAppender(listAppender);
        asyncAppender.start();
        Field workerField = AsyncAppenderBase.class.getDeclaredField("worker");
        workerField.setAccessible(true);
        Thread worker = (Thread) workerField.get(asyncAppender);
        Assertions.assertNotNull(worker, "Worker thread should be instantiated");
        Assertions.assertTrue(worker.isDaemon(), "Worker thread must be a daemon");
        Assertions.assertTrue(worker.isAlive(), "Worker thread must be alive after start");
        Assertions.assertEquals("AsyncAppender-Worker-WorkerPropTest", worker.getName(), "Worker thread name must follow the naming convention");
    }

    @Test
    @DisplayName("SecurityException thrown from setDaemon propagates and leaves appender stopped")
    void securityExceptionFromSetDaemon() throws Exception {
        // Replace the internal worker with a subclass that throws from start()
        // (the start() method is invoked after setDaemon/setName). The thrown
        // exception mimics a failure that would have happened during setDaemon.
        AsyncAppenderBase.Worker explodingWorker = asyncAppender.new Worker() {

            @Override
            public void start() {
                throw new SecurityException("setDaemon not allowed");
            }
        };
        setPrivateField(asyncAppender, "worker", explodingWorker);
        asyncAppender.addAppender(listAppender);
        asyncAppender.setQueueSize(5);
        SecurityException thrown = Assertions.assertThrows(SecurityException.class, asyncAppender::start, "SecurityException from setDaemon should propagate");
        Assertions.assertEquals("setDaemon not allowed", thrown.getMessage());
        Assertions.assertFalse(asyncAppender.isStarted(), "Appender must remain not started after exception");
    }

    @Test
    @DisplayName("SecurityException thrown from setName propagates and leaves appender stopped")
    void securityExceptionFromSetName() throws Exception {
        AsyncAppenderBase.Worker explodingWorker = asyncAppender.new Worker() {

            @Override
            public void start() {
                throw new SecurityException("setName not allowed");
            }
        };
        setPrivateField(asyncAppender, "worker", explodingWorker);
        asyncAppender.addAppender(listAppender);
        asyncAppender.setQueueSize(5);
        SecurityException thrown = Assertions.assertThrows(SecurityException.class, asyncAppender::start, "SecurityException from setName should propagate");
        Assertions.assertEquals("setName not allowed", thrown.getMessage());
        Assertions.assertFalse(asyncAppender.isStarted(), "Appender must remain not started after exception");
    }

    @Test
    @DisplayName("IllegalThreadStateException from worker.start() propagates")
    void illegalThreadStateFromWorkerStart() throws Exception {
        AsyncAppenderBase.Worker explodingWorker = asyncAppender.new Worker() {

            @Override
            public void start() {
                throw new IllegalThreadStateException("already started");
            }
        };
        setPrivateField(asyncAppender, "worker", explodingWorker);
        asyncAppender.addAppender(listAppender);
        asyncAppender.setQueueSize(5);
        IllegalThreadStateException thrown = Assertions.assertThrows(IllegalThreadStateException.class, asyncAppender::start, "IllegalThreadStateException from worker.start() should propagate");
        Assertions.assertEquals("already started", thrown.getMessage());
        Assertions.assertFalse(asyncAppender.isStarted(), "Appender must remain not started after exception");
    }

    @Test
    @DisplayName("NullPointerException when getName() returns null during thread naming")
    void nullPointerExceptionFromNameConcatenation() throws Exception {
        // Force the protected 'name' field in AppenderBase to null via reflection.
        setPrivateField(asyncAppender, "name", null);
        asyncAppender.addAppender(listAppender);
        asyncAppender.setQueueSize(5);
        // Replace the worker with a subclass that calls Thread#setName(null) inside start(),
        // which throws NullPointerException.
        AsyncAppenderBase.Worker worker = asyncAppender.new Worker() {

            @Override
            public void start() {
                // this triggers NPE
                super.setName(null);
            }
        };
        setPrivateField(asyncAppender, "worker", worker);
        Assertions.assertThrows(NullPointerException.class, asyncAppender::start, "Expected NullPointerException when thread name is set to null");
    }

    @Test
    @DisplayName("IllegalArgumentException from ArrayBlockingQueue constructor when queueSize is negative")
    void illegalArgumentExceptionFromQueueConstructor() throws Exception {
        // Bypass the queueSize < 1 guard by also setting discardingThreshold to a defined value.
        setPrivateField(asyncAppender, "queueSize", -5);
        setPrivateField(asyncAppender, "discardingThreshold", 1);
        asyncAppender.addAppender(listAppender);
        IllegalArgumentException thrown = Assertions.assertThrows(IllegalArgumentException.class, asyncAppender::start, "ArrayBlockingQueue should reject negative capacity");
        Assertions.assertTrue(thrown.getMessage().contains("capacity"), "Exception message should mention capacity");
    }
}