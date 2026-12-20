package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.LifeCycleManager;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_getLifeCycleManager_22_SBDTest {

    @Test
    public void testGetLifeCycleManager() {
        // Arrange: create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // Act: retrieve the LifeCycleManager for the first time
        LifeCycleManager firstCall = context.getLifeCycleManager();

        // Assert: the returned manager should not be null and be of the correct type
        assertNotNull("LifeCycleManager should be instantiated on first call", firstCall);
        assertTrue("Returned object should be an instance of LifeCycleManager",
                firstCall instanceof LifeCycleManager);

        // Act: retrieve the manager a second time
        LifeCycleManager secondCall = context.getLifeCycleManager();

        // Assert: the same instance must be returned (lazy initialization & caching)
        assertSame("Subsequent calls must return the same LifeCycleManager instance",
                firstCall, secondCall);
    }
}
