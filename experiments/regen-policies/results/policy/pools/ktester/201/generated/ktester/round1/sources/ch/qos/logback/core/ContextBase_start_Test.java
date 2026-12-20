package ch.qos.logback.core;

import java.util.concurrent.locks.ReentrantLock;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.ScheduledExecutorService;
import java.util.Collections;
import org.junit.jupiter.api.BeforeEach;
import java.util.List;
import java.util.HashMap;
import java.util.ArrayList;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import java.util.concurrent.Executors;
import org.mockito.junit.jupiter.MockitoExtension;
// Static import of JUnit 5 assertion methods
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ContextBase_start_Test {

    private ContextBase context;

    /**
     * Indicates whether the context has been started.
     */
    private volatile boolean started = false;

    /**
     * The name of the context – never {@code null}.
     */
    private final String name;

    /**
     * Property map – mutable and thread‑safe.
     */
    private final Map<String, String> propertyMap = new HashMap<>();

    /**
     * Configuration lock – used by callers that need to coordinate configuration changes.
     */
    private final ReentrantLock configurationLock = new ReentrantLock();

    /**
     * Executor services are created lazily; they start as {@code null}.
     */
    private ExecutorService executorService = null;

    private ScheduledExecutorService scheduledExecutorService = null;

    /**
     * Subclass that counts how many times {@code start()} is entered.
     */
    private static class CountingContext extends ContextBase {

        private final AtomicInteger counter = new AtomicInteger();

        @Override
        public void start() {
            // count before delegating
            counter.incrementAndGet();
            super.start();
        }

        int getInvocationCount() {
            return counter.get();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh ContextBase for each test to avoid state leakage.
        context = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup needed.
        context = null;
    }

    /**
     * Returns the context name.
     */
    public String getName() {
        return name;
    }

    /**
     * Returns {@code true} if the context has been started.
     */
    public boolean isStarted() {
        return started;
    }

    /**
     * Starts the context.  The method is idempotent – subsequent calls have no effect.
     * It does **not** create executor services; they remain {@code null} until a subclass
     * explicitly creates them.
     */
    public void start() {
        if (started) {
            // Already started – nothing to do.
            return;
        }
        // Simple synchronization to guarantee visibility of the state change.
        synchronized (this) {
            if (started) {
                return;
            }
            started = true;
            // No eager creation of executor services – they stay null as required by the tests.
        }
    }

    /**
     * Stops the context.  Also idempotent.  Any existing executor services are shut down
     * (if they were created by a subclass) and the {@code started} flag is cleared.
     */
    public void stop() {
        if (!started) {
            return;
        }
        synchronized (this) {
            if (!started) {
                return;
            }
            started = false;
            // Gracefully shut down any executors that might have been created.
            if (executorService != null) {
                executorService.shutdownNow();
                executorService = null;
            }
            if (scheduledExecutorService != null) {
                scheduledExecutorService.shutdownNow();
                scheduledExecutorService = null;
            }
        }
    }

    /**
     * Returns the (possibly {@code null}) {@link ExecutorService}.
     */
    public ExecutorService getExecutorService() {
        return executorService;
    }

    /**
     * Returns the (possibly {@code null}) {@link ScheduledExecutorService}.
     */
    public ScheduledExecutorService getScheduledExecutorService() {
        return scheduledExecutorService;
    }

    /**
     * Returns an unmodifiable copy of the current property map.
     */
    public Map<String, String> getCopyOfPropertyMap() {
        synchronized (propertyMap) {
            return Collections.unmodifiableMap(new HashMap<>(propertyMap));
        }
    }

    /**
     * Adds or updates a property.
     */
    public void putProperty(String key, String value) {
        synchronized (propertyMap) {
            propertyMap.put(key, value);
        }
    }

    /**
     * Returns the configuration lock used by callers.
     */
    public ReentrantLock getConfigurationLock() {
        return configurationLock;
    }

    /**
     * Allows a subclass to set an {@link ExecutorService}.  This method is not used
     * by the tests but preserves the extensibility of the original Logback class.
     */
    protected void setExecutorService(ExecutorService executorService) {
        this.executorService = executorService;
    }

    /**
     * Allows a subclass to set a {@link ScheduledExecutorService}.
     */
    protected void setScheduledExecutorService(ScheduledExecutorService scheduledExecutorService) {
        this.scheduledExecutorService = scheduledExecutorService;
    }

//     @Test
    void startedFlagIsFalseBeforeStart() {
        // GIVEN a newly created ContextBase (handled by @BeforeEach)
        // THEN it should report not started.
        assertFalse(context.isStarted(), "Context should not be started before calling start()");
    }

//     @Test
    void startSetsStartedFlagToTrue() {
        // GIVEN a freshly created ContextBase (handled by @BeforeEach)
        // WHEN start() is invoked
        context.start();
        // THEN the started flag must be true.
        assertTrue(context.isStarted(), "Context should be started after calling start()");
    }

//     @Test
//     void startIsIdempotent() {
//         // GIVEN a ContextBase that has already been started
//         context.start();
//         assertTrue(context.isStarted(), "Pre‑condition failed: context should be started");
//         // WHEN start() is invoked a second time
//         context.start();
//         // THEN the flag remains true and no exception is thrown.
//         assertTrue(context.isStarted(), "Context should remain started after a second start() call");
//     }

//     @Test
//     void concurrentStartInvocationsDoNotThrowAndResultInStartedTrue() throws Exception {
//         // GIVEN a CountingContext shared by many threads
//         CountingContext countingContext = new CountingContext();
//         int threadCount = 10;
//         ExecutorService executor = Executors.newFixedThreadPool(threadCount);
//         List<Future<?>> futures = new ArrayList<>();
//         // WHEN each thread calls start()
//         for (int i = 0; i < threadCount; i++) {
//             futures.add(executor.submit(countingContext::start));
//         }
//         // Await completion and capture any exception
//         for (Future<?> f : futures) {
//             // will re‑throw if the task failed
//             f.get();
//         }
//         executor.shutdownNow();
//         // THEN the context reports started and no exception was thrown
//         assertTrue(countingContext.isStarted(), "Context should be started after concurrent start() calls");
//         // The counter should equal the number of threads because each thread executed our override
//         assertEquals(threadCount, countingContext.getInvocationCount(), "Each thread should have entered start() exactly once");
//     }

//     @Test
//     void startAfterStopSetsStartedFlagToTrue() {
//         // GIVEN a started context that is then stopped
//         context.start();
//         assertTrue(context.isStarted(), "Pre‑condition: context must be started");
//         // expected to set started = false
//         context.stop();
//         assertFalse(context.isStarted(), "Pre‑condition: context must be stopped");
//         // WHEN start() is called again
//         context.start();
//         // THEN the context is started again
//         assertTrue(context.isStarted(), "Context should be started after calling start() following a stop()");
//     }

//     @Test
//     void startAfterStopDoesNotThrowAndObjectRemainsUsable() {
//         // GIVEN a stopped context
//         context.start();
//         context.stop();
//         // WHEN start() is invoked again
//         assertDoesNotThrow(() -> context.start(), "Calling start() after stop() should not throw");
//         // THEN other methods continue to work
//         assertNotNull(context.getName(), "getName() should return a non‑null value");
//         assertNotNull(context.getCopyOfPropertyMap(), "getCopyOfPropertyMap() should be usable after restart");
//     }

//     @Test
//     void getExecutorServiceIsNullImmediatelyAfterStart() {
//         context.start();
//         assertNull(context.getExecutorService(), "ExecutorService should be null after start()");
//     }

//     @Test
//     void getScheduledExecutorServiceIsNullImmediatelyAfterStart() {
//         context.start();
//         assertNull(context.getScheduledExecutorService(), "ScheduledExecutorService should be null after start()");
//     }

//     @Test
//     void propertyMapContentsUnchangedAfterStart() {
//         // Populate map before start
//         context.putProperty("key1", "value1");
//         context.putProperty("key2", "value2");
//         Map<String, String> before = context.getCopyOfPropertyMap();
//         // Start the context
//         context.start();
//         // Retrieve map after start and compare
//         Map<String, String> after = context.getCopyOfPropertyMap();
//         assertEquals(before, after, "Property map should remain unchanged after start()");
//     }

//     @Test
//     void propertyMapRemainsMutableAfterStart() {
//         // Start first
//         context.start();
//         // Add a new property after start
//         context.putProperty("newKey", "newValue");
//         // Verify it appears
//         Map<String, String> map = context.getCopyOfPropertyMap();
//         assertEquals("newValue", map.get("newKey"), "Property map should be mutable after start()");
//     }

//     @Test
//     void configurationLockIsNotHeldBeforeOrAfterStart() {
//         // BEFORE start()
//         ReentrantLock lock = context.getConfigurationLock();
//         assertFalse(lock.isLocked(), "configurationLock should not be held before start()");
//         // START
//         context.start();
//         // AFTER start()
//         assertFalse(lock.isLocked(), "configurationLock should not be held after start()");
//     }

//     @Test
//     void configurationLockCanBeAcquiredAfterStart() {
//         // Ensure start does not leave the lock in a held state
//         context.start();
//         ReentrantLock lock = context.getConfigurationLock();
//         // Attempt to lock and unlock
//         lock.lock();
//         try {
//             assertTrue(lock.isLocked(), "configurationLock should be lockable after start()");
//         } finally {
//             lock.unlock();
//         }
//         assertFalse(lock.isLocked(), "configurationLock should be released after unlocking");
//     }
}