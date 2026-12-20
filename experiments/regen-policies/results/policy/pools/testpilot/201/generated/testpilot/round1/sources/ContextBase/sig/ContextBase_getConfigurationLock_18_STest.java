package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Tests for {@link ContextBase#getConfigurationLock()}.
 */
public class ContextBase_getConfigurationLock_18_STest {

    @Test
    public void testGetConfigurationLock() {
        // Arrange: create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // Act: obtain the configuration lock twice
        ReentrantLock lock1 = context.getConfigurationLock();
        ReentrantLock lock2 = context.getConfigurationLock();

        // Assert: the lock is non‑null
        assertNotNull("Configuration lock should not be null", lock1);
        // Assert: both calls return the same lock instance
        assertSame("Subsequent calls must return the same lock instance", lock1, lock2);
        // Assert: the lock is not held by any thread initially
        assertTrue("Lock should be free initially", lock1.tryLock());
        // Release the lock we just acquired for the tryLock check
        lock1.unlock();

        // Additional sanity check: the lock is re‑entrant
        lock1.lock();
        try {
            // The current thread already holds the lock, so a second lock call must succeed
            lock1.lock();
            // If we reach here, re‑entrancy works
        } finally {
            // Unlock twice to balance the two lock() calls above
            lock1.unlock();
            lock1.unlock();
        }

        // Finally, ensure the lock is again free
        assertTrue("Lock should be free after unlocking", lock1.tryLock());
        lock1.unlock();
    }
}
