package ch.qos.logback.core;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;

public class ContextBase_getLifeCycleManager_22_STest {

    @Test
    public void testGetLifeCycleManager() {
        // Arrange: create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // Act: obtain the LifeCycleManager twice
        ContextBase.LifeCycleManager manager1 = context.getLifeCycleManager();
        ContextBase.LifeCycleManager manager2 = context.getLifeCycleManager();

        // Assert: the manager is never null
        assertNotNull("LifeCycleManager should not be null", manager1);

        // Assert: subsequent calls return the same instance (caching)
        assertSame("Subsequent calls must return the same LifeCycleManager instance", manager1, manager2);

        // Assert: the returned object implements the LifeCycle SPI
        assertTrue("LifeCycleManager should implement LifeCycle", manager1 instanceof LifeCycle);
    }
}
