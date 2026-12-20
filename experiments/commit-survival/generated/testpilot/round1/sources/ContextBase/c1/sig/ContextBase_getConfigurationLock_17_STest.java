package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_getConfigurationLock_17_STest {

    @Test
    public void testGetConfigurationLock() {
        // Arrange: create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // Act: obtain the configuration lock twice
        Object lockFirst = context.getConfigurationLock();
        Object lockSecond = context.getConfigurationLock();

        // Assert: the lock is never null
        assertNotNull("Configuration lock must not be null", lockFirst);

        // Assert: the same instance is returned on subsequent calls
        assertSame("Configuration lock should be the same object on each call", lockFirst, lockSecond);
    }
}
