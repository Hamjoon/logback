package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.LifeCycleManagerBase;   // corrected import
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_getLifeCycleManager_23_SDTest {

    @Test
    public void testGetLifeCycleManager() {
        // Arrange: create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // Act: obtain the LifeCycleManager twice
        LifeCycleManagerBase managerFirst = context.getLifeCycleManager();
        LifeCycleManagerBase managerSecond = context.getLifeCycleManager();

        // Assert: the manager is not null
        assertNotNull("LifeCycleManager should not be null", managerFirst);

        // Assert: the returned object is of the expected type
        assertTrue("Returned object should be an instance of LifeCycleManagerBase",
                managerFirst instanceof LifeCycleManagerBase);

        // Assert: subsequent calls return the same instance (lazy‑initialised singleton)
        assertSame("Subsequent calls must return the same LifeCycleManager instance",
                managerFirst, managerSecond);
    }
}
