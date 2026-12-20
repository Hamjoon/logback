package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.util.ExecutorServiceUtil;
import ch.qos.logback.core.util.NetworkAddressUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.concurrent.locks.ReentrantLock;

// ch.qos.logback.core.ContextBase
// public ReentrantLock getConfigurationLock()
// public ReentrantLock getConfigurationLock() {
//         return configurationLock;
//     }
public class ContextBase_getConfigurationLock_18_SBTest {

    @Test
    public void testGetConfigurationLock() {
        // Arrange
        ContextBase context = new ContextBase();

        // Act
        ReentrantLock lockFirstCall = context.getConfigurationLock();
        ReentrantLock lockSecondCall = context.getConfigurationLock();

        // Assert: lock is not null
        assertNotNull("Configuration lock should not be null", lockFirstCall);

        // Assert: subsequent calls return the same instance
        assertSame("Subsequent calls should return the same lock instance", lockFirstCall, lockSecondCall);

        // Assert: lock is initially unlocked
        assertFalse("Lock should not be held initially", lockFirstCall.isLocked());

        // Exercise lock/unlock to verify behaviour
        lockFirstCall.lock();
        try {
            assertTrue("Lock should be held after lock()", lockFirstCall.isLocked());
            assertEquals("Hold count should be 1 after a single lock()", 1, lockFirstCall.getHoldCount());
        } finally {
            lockFirstCall.unlock();
        }

        // Assert: lock is released after unlock
        assertFalse("Lock should be released after unlock()", lockFirstCall.isLocked());
    }
}
