package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Tests for {@link ContextBase#getConfigurationLock()}.
 */
public class ContextBase_getConfigurationLock_18_SBTest {

    @Test
    public void testGetConfigurationLock() {
        // Arrange: create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // Act: retrieve the configuration lock twice
        ReentrantLock lockFirstCall = context.getConfigurationLock();
        ReentrantLock lockSecondCall = context.getConfigurationLock();

        // Assert: the lock is not null
        assertNotNull("Configuration lock should not be null", lockFirstCall);

        // Assert: both calls return the same lock instance
        assertSame("Subsequent calls should return the same ReentrantLock instance",
                lockFirstCall, lockSecondCall);

        // Additional sanity check: the lock should be unlocked initially
        assertTrue("Lock should not be held by any thread initially", !lockFirstCall.isLocked());

        // Try to acquire the lock to ensure it behaves like a normal ReentrantLock
        lockFirstCall.lock();
        try {
            assertTrue("Lock should be held after lock()", lockFirstCall.isHeldByCurrentThread());
        } finally {
            lockFirstCall.unlock();
        }

        // After unlocking, it should be free again
        assertTrue("Lock should be released after unlock()", !lockFirstCall.isLocked());
    }
}
