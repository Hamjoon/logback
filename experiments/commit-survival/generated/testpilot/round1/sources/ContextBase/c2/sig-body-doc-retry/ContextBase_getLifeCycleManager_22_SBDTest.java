package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_getLifeCycleManager_22_SBDTest {

    @Test
    public void testGetLifeCycleManager() {
        // Arrange: create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // Act: retrieve the LifeCycleManager for the first time
        Object firstCall = context.getLifeCycleManager();

        // Assert: the returned manager should not be null
        assertNotNull("LifeCycleManager should be instantiated on first call", firstCall);

        // Act: retrieve the manager a second time
        Object secondCall = context.getLifeCycleManager();

        // Assert: the same instance must be returned (lazy initialization & caching)
        assertSame("Subsequent calls must return the same LifeCycleManager instance",
                firstCall, secondCall);
    }
}
