package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.LifeCycleManager;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_getLifeCycleManager_22_STest {

    @Test
    public void testGetLifeCycleManager() {
        // Arrange: create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // Act: obtain the LifeCycleManager twice
        LifeCycleManager managerFirstCall = context.getLifeCycleManager();
        LifeCycleManager managerSecondCall = context.getLifeCycleManager();

        // Assert: the manager is never null
        assertNotNull("LifeCycleManager should not be null", managerFirstCall);

        // Assert: both calls return the same instance (caching / synchronization)
        assertSame("Subsequent calls must return the same LifeCycleManager instance",
                managerFirstCall, managerSecondCall);

        // Assert: the returned object is of the expected type
        assertTrue("Returned object must be an instance of LifeCycleManager",
                managerFirstCall instanceof LifeCycleManager);
    }
}
