package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.LifeCycleManager;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_getLifeCycleManager_23_STest {

    @Test
    public void testGetLifeCycleManager() {
        // Arrange: create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // Act: obtain the LifeCycleManager twice
        LifeCycleManager firstCall = context.getLifeCycleManager();
        LifeCycleManager secondCall = context.getLifeCycleManager();

        // Assert: the manager is never null
        assertNotNull("LifeCycleManager should not be null", firstCall);

        // Assert: subsequent calls return the same instance (cached)
        assertSame("Subsequent calls must return the same LifeCycleManager instance",
                firstCall, secondCall);

        // Assert: the manager is correctly associated with this context
        assertSame("LifeCycleManager's context should be the ContextBase instance",
                context, firstCall.getContext());
    }
}
