package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import java.util.concurrent.locks.ReentrantLock;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

@ExtendWith(MockitoExtension.class)
class ContextBase_getConfigurationLock_Test {

    private ContextBase context;

    @BeforeEach
    void setupBeforeEach() {
        // ContextBase has a no‑arg constructor that only initializes internal maps.
        // The constructor does not require any external resources.
        context = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly discard the instance; helps the GC in long test runs.
        context = null;
    }

    @Test
    void lockIsNotNull() {
        ReentrantLock lock = context.getConfigurationLock();
        assertNotNull(lock, "Configuration lock should never be null");
    }

    @Test
    void lockIsSameInstanceOnRepeatedCalls() {
        ReentrantLock first = context.getConfigurationLock();
        ReentrantLock second = context.getConfigurationLock();
        assertSame(first, second, "Repeated calls must return the same lock instance");
    }

    @Test
    void lockIsInitiallyUnlocked() {
        ReentrantLock lock = context.getConfigurationLock();
        assertFalse(lock.isLocked(), "Lock should be free immediately after ContextBase construction");
    }

    @Test
    void lockAcquireAndReleaseWorks() {
        ReentrantLock lock = context.getConfigurationLock();
        // Acquire
        lock.lock();
        assertTrue(lock.isLocked(), "Lock should report as held after lock()");
        // Release
        lock.unlock();
        assertFalse(lock.isLocked(), "Lock should be free after unlock()");
    }

    @Test
    void lockIsReentrant() {
        ReentrantLock lock = context.getConfigurationLock();
        // First acquisition
        lock.lock();
        assertTrue(lock.isLocked(), "Lock should be held after first lock()");
        // Re‑entrant acquisition
        lock.lock();
        assertTrue(lock.isLocked(), "Lock should still be held after re‑entrant lock()");
        // Release one level
        lock.unlock();
        assertTrue(lock.isLocked(), "Lock should remain held until the final unlock()");
        // Final release
        lock.unlock();
        assertFalse(lock.isLocked(), "Lock should be free after the final unlock()");
    }

    /**
     * The lock created by ContextBase must be a non‑fair ReentrantLock.
     */
    @Test
    void lockIsNonFair() {
        ReentrantLock lock = context.getConfigurationLock();
        assertFalse(lock.isFair(), "Configuration lock should be non‑fair (default ReentrantLock)");
    }

    /**
     * After start() and stop() the same lock instance is returned and it is unlocked.
     */
    @Test
    void lockPersistsAcrossStartStopLifecycle() {
        ReentrantLock before = context.getConfigurationLock();
        // invoke lifecycle methods – they are no‑ops but must not replace the lock
        context.start();
        context.stop();
        ReentrantLock after = context.getConfigurationLock();
        assertSame(before, after, "Lock instance must stay the same after start/stop");
        assertFalse(after.isLocked(), "Lock must be unlocked after lifecycle calls");
    }

    /**
     * After reset() the same lock instance is returned and it is unlocked.
     */
    @Test
    void lockPersistsAcrossReset() {
        ReentrantLock before = context.getConfigurationLock();
        // Ensure the lock is unlocked before calling reset()
        assertFalse(before.isLocked(), "Pre‑condition: lock should be unlocked before reset");
        context.reset();
        ReentrantLock after = context.getConfigurationLock();
        assertSame(before, after, "Lock instance must stay the same after reset");
        assertFalse(after.isLocked(), "Lock must be unlocked after reset");
    }

    /**
     * Multiple threads must obtain the exact same lock instance (reference equality).
     */
    @Test
    void lockReferenceEqualityAcrossThreads() throws InterruptedException, ExecutionException {
        final int THREAD_COUNT = 10;
        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
        List<Callable<ReentrantLock>> tasks = new ArrayList<>();
        // Each task retrieves the lock from the shared ContextBase instance
        for (int i = 0; i < THREAD_COUNT; i++) {
            tasks.add(() -> context.getConfigurationLock());
        }
        List<Future<ReentrantLock>> futures = executor.invokeAll(tasks);
        executor.shutdown();
        assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS), "Executor did not terminate in time");
        ReentrantLock mainThreadLock = context.getConfigurationLock();
        for (Future<ReentrantLock> f : futures) {
            ReentrantLock lockFromThread = f.get();
            assertSame(mainThreadLock, lockFromThread, "All threads must receive the same ReentrantLock instance");
        }
    }

    /**
     * Immediately after construction, tryLock() must succeed (lock is free).
     */
    @Test
    void initialTryLockSucceeds() {
        ReentrantLock lock = context.getConfigurationLock();
        assertTrue(lock.tryLock(), "tryLock() should succeed on a freshly constructed lock");
        // Clean up – release the lock so that other tests are not affected
        lock.unlock();
    }

    /**
     * Lock, verify tryLock() fails for other threads, then unlock and verify tryLock() succeeds again.
     */
    @Test
    void lockAcquireAndTryLockBehavior() throws InterruptedException, ExecutionException {
        ReentrantLock lock = context.getConfigurationLock();
        // Main thread acquires the lock
        lock.lock();
        assertTrue(lock.isLocked(), "Lock should be held after main thread lock()");
        // In another thread, tryLock() must fail because the lock is held by a different thread
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Future<Boolean> tryLockResult = executor.submit(() -> lock.tryLock());
        assertFalse(tryLockResult.get(), "tryLock() in another thread must fail while lock is held");
        executor.shutdownNow();
        // Release the lock and verify tryLock() succeeds again
        lock.unlock();
        assertFalse(lock.isLocked(), "Lock should be free after unlock()");
        assertTrue(lock.tryLock(), "tryLock() should succeed after lock is released");
        // final cleanup
        lock.unlock();
    }
}
