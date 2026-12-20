package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import java.util.concurrent.locks.ReentrantLock;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ContextBase_getConfigurationLock_Test {

    private ContextBase context;

    @BeforeEach
    void setupBeforeEach() {
        // ContextBase has a no‑arg constructor that initializes the lock
        context = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly necessary but keeps the pattern consistent
        context = null;
    }

    @Test
    void getConfigurationLock_returnsNonNullReentrantLock() {
        ReentrantLock lock = context.getConfigurationLock();
        assertNotNull(lock, "Configuration lock should not be null");
        assertTrue(lock instanceof ReentrantLock, "Lock should be an instance of ReentrantLock");
    }

    @Test
    void getConfigurationLock_returnsSameInstanceOnRepeatedCalls() {
        ReentrantLock first = context.getConfigurationLock();
        ReentrantLock second = context.getConfigurationLock();
        assertSame(first, second, "Repeated calls should return the same lock instance");
    }

    @Test
    void configurationLock_initialStateIsUnlocked() {
        ReentrantLock lock = context.getConfigurationLock();
        assertFalse(lock.isLocked(), "Lock should be unlocked before any acquire");
    }

    @Test
    void configurationLock_canBeAcquiredAndReleased() {
        ReentrantLock lock = context.getConfigurationLock();
        // Acquire
        lock.lock();
        try {
            assertTrue(lock.isLocked(), "Lock should be reported as locked after lock()");
            // Re‑entrancy: same thread can lock again
            lock.lock();
            try {
                assertTrue(lock.isLocked(), "Lock should still be locked after re‑entrant lock()");
            } finally {
                // release re‑entrant acquisition
                lock.unlock();
            }
        } finally {
            // release original acquisition
            lock.unlock();
        }
        // After releasing both acquisitions, the lock should be free again
        assertFalse(lock.isLocked(), "Lock should be unlocked after all unlocks");
    }

    @Test
    void configurationLock_tryLockBehavior() {
        ReentrantLock lock = context.getConfigurationLock();
        // First tryLock should succeed
        assertTrue(lock.tryLock(), "First tryLock should succeed");
        try {
            assertTrue(lock.isLocked(), "Lock should be locked after successful tryLock");
            // Second tryLock from the same thread should also succeed (re‑entrant)
            assertTrue(lock.tryLock(), "Second tryLock (re‑entrant) should succeed");
        } finally {
            // Unlock twice to balance the two successful lock acquisitions
            lock.unlock();
            lock.unlock();
        }
        // After unlocking, the lock must be free again
        assertFalse(lock.isLocked(), "Lock should be unlocked after releasing both acquisitions");
    }
}
