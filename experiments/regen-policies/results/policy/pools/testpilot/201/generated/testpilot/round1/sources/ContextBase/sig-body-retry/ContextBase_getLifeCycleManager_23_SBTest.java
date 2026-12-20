package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link ContextBase#getLifeCycleManager()}.
 */
public class ContextBase_getLifeCycleManager_23_SBTest {

    @Test
    public void testGetLifeCycleManager() {
        // Arrange: create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // Act: retrieve the LifeCycleManager twice
        Object firstCall = context.getLifeCycleManager();
        Object secondCall = context.getLifeCycleManager();

        // Assert: the manager is not null
        assertNotNull("LifeCycleManager should not be null on first call", firstCall);

        // Assert: subsequent calls return the same instance (singleton behaviour)
        assertSame("Subsequent calls should return the same LifeCycleManager instance",
                firstCall, secondCall);
    }
}
