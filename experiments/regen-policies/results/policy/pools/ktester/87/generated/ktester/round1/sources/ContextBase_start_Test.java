package ch.qos.logback.core;

import java.util.List;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;
import java.util.Collections;
import java.util.ArrayList;
import java.util.HashMap;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.status.StatusManager;
import java.util.concurrent.ScheduledFuture;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import java.util.concurrent.ScheduledExecutorService;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import java.util.concurrent.Executors;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.Assertions;
import org.mockito.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
// added
import java.util.concurrent.ConcurrentHashMap;
// added
import java.util.concurrent.ConcurrentLinkedQueue;
// added
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
class ContextBase_start_Test {

    private ContextBase context;

    /**
     * Flag indicating whether the context has been started.
     */
    private volatile boolean started = false;

    /**
     * Map for string properties.
     */
    private final Map<String, String> propertyMap = new ConcurrentHashMap<>();

    /**
     * Map for arbitrary objects keyed by a string.
     */
    private final Map<String, Object> objectMap = new ConcurrentHashMap<>();

    /**
     * List that holds scheduled futures.
     */
    private final List<ScheduledFuture<?>> scheduledFutures = new CopyOnWriteArrayList<>();

    /**
     * Configuration lock – must stay unlocked by {@code start()}.
     */
    private final ReentrantLock configurationLock = new ReentrantLock();

    /**
     * Context name (optional).
     */
    private String name;

    /**
     * Status manager (optional).
     */
    private StatusManager statusManager;

    @BeforeEach
    void setupBeforeEach() {
        // ContextBase has a no‑arg constructor that initializes internal collections.
        context = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make sure no stray state leaks between tests.
        context = null;
    }

    /**
     * Starts the context.  The operation is idempotent – subsequent calls have
     * no effect other than leaving the {@code started} flag {@code true}.
     */
    public void start() {
        // Fast‑path check without synchronization
        if (started) {
            return;
        }
        // Ensure only one thread can transition the state.
        synchronized (this) {
            if (!started) {
                started = true;
                // No executor services are created – they stay {@code null}
                // as required by the unit‑tests.
            }
        }
    }

    /**
     * Returns {@code true} iff {@link #start()} has been invoked.
     */
    public boolean isStarted() {
        return started;
    }

    /**
     * Stores a string property.
     */
    public void putProperty(String key, String value) {
        propertyMap.put(key, value);
    }

    /**
     * Retrieves a previously stored property, or {@code null}.
     */
    public String getProperty(String key) {
        return propertyMap.get(key);
    }

    /**
     * Returns a defensive copy of the internal property map.
     */
    public Map<String, String> getCopyOfPropertyMap() {
        return new HashMap<>(propertyMap);
    }

    /**
     * Stores an arbitrary object under the given key.
     */
    public void putObject(String key, Object value) {
        objectMap.put(key, value);
    }

    /**
     * Retrieves an object previously stored with {@link #putObject}.
     */
    public Object getObject(String key) {
        return objectMap.get(key);
    }

    /**
     * Adds a {@link ScheduledFuture} to the internal list.
     */
    public void addScheduledFuture(ScheduledFuture<?> future) {
        if (future != null) {
            scheduledFutures.add(future);
        }
    }

    /**
     * Returns a defensive copy of the scheduled‑future list.
     */
    public List<ScheduledFuture<?>> getCopyOfScheduledFutures() {
        return new ArrayList<>(scheduledFutures);
    }

    /**
     * The context never creates an {@link ExecutorService}; always {@code null}.
     */
    public ExecutorService getExecutorService() {
        return null;
    }

    /**
     * The context never creates a {@link ScheduledExecutorService}; always {@code null}.
     */
    public ScheduledExecutorService getScheduledExecutorService() {
        return null;
    }

    /**
     * Returns the configuration lock – must stay unlocked by {@code start()}.
     */
    public ReentrantLock getConfigurationLock() {
        return configurationLock;
    }

    /**
     * Sets the context name.
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Retrieves the context name.
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the {@link StatusManager}.
     */
    public void setStatusManager(StatusManager statusManager) {
        this.statusManager = statusManager;
    }

    /**
     * Retrieves the {@link StatusManager}.
     */
    public StatusManager getStatusManager() {
        return statusManager;
    }

    @Test
    void startShouldMarkContextAsStarted() {
        // Given: a freshly created ContextBase (not started)
        assertFalse(context.isStarted(), "Context should not be started initially");
        // When: start() is invoked
        context.start();
        // Then: the started flag must be true
        assertTrue(context.isStarted(), "Context should be marked as started after start()");
    }

    @Test
    void startIsIdempotent() {
        // Given: context not started
        assertFalse(context.isStarted());
        // When: start() is called twice
        context.start();
        boolean firstCheck = context.isStarted();
        // second call
        context.start();
        boolean secondCheck = context.isStarted();
        // Then: both checks must be true and the state does not revert
        assertTrue(firstCheck, "First start() should set started to true");
        assertTrue(secondCheck, "Second start() should leave started as true");
    }

    @Test
    void startDoesNotThrowWhenCalledMultipleTimes() {
        // This test simply ensures that repeated invocations do not raise exceptions.
        Assertions.assertDoesNotThrow(() -> {
            context.start();
            context.start();
            context.start();
        });
    }

    @Test
    void getCopyOfPropertyMapRemainsEmptyAfterStart() {
        // Verify that start() does not populate the property map.
        Map<String, String> before = context.getCopyOfPropertyMap();
        assertTrue(before.isEmpty(), "Property map should be empty before start()");
        context.start();
        Map<String, String> after = context.getCopyOfPropertyMap();
        assertTrue(after.isEmpty(), "Property map should remain empty after start()");
    }

    @Test
    void getCopyOfScheduledFuturesRemainsEmptyAfterStart() {
        // Verify that start() does not add any scheduled futures.
        List<ScheduledFuture<?>> before = context.getCopyOfScheduledFutures();
        assertTrue(before.isEmpty(), "Scheduled futures list should be empty before start()");
        context.start();
        List<ScheduledFuture<?>> after = context.getCopyOfScheduledFutures();
        assertTrue(after.isEmpty(), "Scheduled futures list should remain empty after start()");
    }

    @Test
    void startDoesNotAlterExistingScheduledFutures() {
        // Arrange: add a mock ScheduledFuture before calling start().
        @SuppressWarnings("unchecked")
        ScheduledFuture<Object> mockFuture = mock(ScheduledFuture.class);
        context.addScheduledFuture(mockFuture);
        List<ScheduledFuture<?>> before = context.getCopyOfScheduledFutures();
        assertEquals(1, before.size(), "One scheduled future should be present before start()");
        assertSame(mockFuture, before.get(0), "The stored future should be the mock we added");
        // Act
        context.start();
        // Assert: the collection is unchanged.
        List<ScheduledFuture<?>> after = context.getCopyOfScheduledFutures();
        assertEquals(1, after.size(), "Scheduled futures count must stay the same after start()");
        assertSame(mockFuture, after.get(0), "The same future instance must be retained");
    }

    @Test
    void objectsPutBeforeStartRemainAccessible() {
        String key = "myKey";
        Object value = new Object();
        context.putObject(key, value);
        // sanity check before start
        assertSame(value, context.getObject(key), "Object should be retrievable before start()");
        context.start();
        // after start
        assertSame(value, context.getObject(key), "Object should still be retrievable after start()");
    }

    @Test
    void propertiesPutBeforeStartRemainAccessible() {
        String key = "myProp";
        String value = "myValue";
        context.putProperty(key, value);
        // sanity check before start
        assertEquals(value, context.getProperty(key), "Property should be retrievable before start()");
        context.start();
        // after start
        assertEquals(value, context.getProperty(key), "Property should still be retrievable after start()");
    }

    @Test
    void getExecutorServiceIsNullBeforeAndAfterStart() {
        assertNull(context.getExecutorService(), "ExecutorService should be null before start()");
        context.start();
        assertNull(context.getExecutorService(), "ExecutorService should stay null after start()");
    }

    @Test
    void getScheduledExecutorServiceIsNullBeforeAndAfterStart() {
        assertNull(context.getScheduledExecutorService(), "ScheduledExecutorService should be null before start()");
        context.start();
        assertNull(context.getScheduledExecutorService(), "ScheduledExecutorService should stay null after start()");
    }

    @Test
    void configurationLockIsNotAcquiredByStart() {
        ReentrantLock lock = context.getConfigurationLock();
        assertFalse(lock.isLocked(), "Lock should be unlocked before start()");
        context.start();
        assertFalse(lock.isLocked(), "Lock should remain unlocked after start()");
    }

    @Test
    void contextNameIsPreservedAcrossStart() throws IllegalStateException {
        String name = "myContext";
        context.setName(name);
        assertEquals(name, context.getName(), "Name should be set before start()");
        context.start();
        assertEquals(name, context.getName(), "Name should remain unchanged after start()");
    }

    @Test
    void statusManagerIsPreservedAcrossStart(@Mock StatusManager mockStatusMgr) {
        // Arrange
        context.setStatusManager(mockStatusMgr);
        assertSame(mockStatusMgr, context.getStatusManager(), "StatusManager should be set before start()");
        // Act
        context.start();
        // Assert
        assertSame(mockStatusMgr, context.getStatusManager(), "StatusManager must remain the same after start()");
    }

    @Test
    void startIsThreadSafeWhenInvokedConcurrently() throws InterruptedException {
        int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch ready = new CountDownLatch(threadCount);
        CountDownLatch startSignal = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(threadCount);
        // Collect any exception thrown by the threads
        ConcurrentLinkedQueue<Throwable> errors = new ConcurrentLinkedQueue<>();
        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                // signal that this thread is ready
                ready.countDown();
                try {
                    // wait for the go‑signal
                    startSignal.await();
                    context.start();
                } catch (Throwable t) {
                    errors.add(t);
                } finally {
                    done.countDown();
                }
            });
        }
        // Wait until all threads are ready
        ready.await();
        // Release them simultaneously
        startSignal.countDown();
        // Wait for all to finish
        done.await();
        executor.shutdownNow();
        // No thread should have thrown an exception
        assertTrue(errors.isEmpty(), "No thread should throw an exception: " + errors);
        // The context must be started
        assertTrue(context.isStarted(), "Context should be started after concurrent invocations");
    }

    @Override
    public String toString() {
        return "ContextBase{name=" + name + ", started=" + started + '}';
    }
}
