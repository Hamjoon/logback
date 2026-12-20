package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.LifeCycleManagerBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link ContextBase#getLifeCycleManager()}.
 */
public class ContextBase_getLifeCycleManager_23_SBDTest {

    @Test
    public void testGetLifeCycleManager() throws Exception {
        // Arrange
        ContextBase context = new ContextBase();

        // Use reflection to verify the private field is initially null (lazy init)
        Field lifeCycleManagerField = ContextBase.class.getDeclaredField("lifeCycleManager");
        lifeCycleManagerField.setAccessible(true);
        assertNull("lifeCycleManager should be null before first call", lifeCycleManagerField.get(context));

        // Act – first call
        LifeCycleManagerBase manager1 = (LifeCycleManagerBase) context.getLifeCycleManager();

        // Assert – non‑null and correct type
        assertNotNull("First call should return a non‑null manager", manager1);
        assertTrue("Returned object should be a LifeCycleManagerBase",
                manager1 instanceof LifeCycleManagerBase);

        // Verify the private field now holds the same instance
        assertSame("Private field should now reference the returned manager",
                manager1, lifeCycleManagerField.get(context));

        // Act – second call
        LifeCycleManagerBase manager2 = (LifeCycleManagerBase) context.getLifeCycleManager();

        // Assert – same instance is returned each time
        assertSame("Subsequent calls must return the same manager instance", manager1, manager2);
    }
}
