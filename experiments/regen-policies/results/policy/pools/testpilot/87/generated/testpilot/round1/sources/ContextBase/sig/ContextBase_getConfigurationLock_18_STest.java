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
    public void testGetConfigurationLock() throws Exception {
        // Arrange: create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // Act: obtain the configuration lock twice
        ReentrantLock lock1 = context.getConfigurationLock();
        ReentrantLock lock2 = context.getConfigurationLock();

        // Assert: the lock is not null and is a ReentrantLock
        assertNotNull("Configuration lock should not be null", lock1);
        assertTrue("Configuration lock should be a ReentrantLock", lock1 instanceof ReentrantLock);

        // Assert: both calls return the same lock instance
        assertSame("Subsequent calls must return the same lock instance", lock1, lock2);

        // Assert: the lock is initially unlocked
        assertTrue("Lock should be free initially", lock1.tryLock());
        // Release the lock we just acquired
        lock1.unlock();

        // Additionally, verify that the lock can be acquired and released safely
        lock1.lock();
        try {
            // Inside the critical section – lock is held by the current thread
            assertTrue("Current thread should hold the lock", lock1.isHeldByCurrentThread());
        } finally {
            lock1.unlock();
        }

        // After unlocking, the lock should be free again
        assertTrue("Lock should be free after unlock", lock1.tryLock());
        lock1.unlock();
    }
}
