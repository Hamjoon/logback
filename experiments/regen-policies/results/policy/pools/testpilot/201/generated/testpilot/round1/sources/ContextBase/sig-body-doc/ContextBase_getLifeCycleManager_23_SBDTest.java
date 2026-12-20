package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.LifeCycleManager;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class ContextBase_getLifeCycleManager_23_SBDTest {

    @Test
    public void testGetLifeCycleManager() throws Exception {
        // Arrange: create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // Use reflection to inspect the private 'lifeCycleManager' field
        Field lcField = ContextBase.class.getDeclaredField("lifeCycleManager");
        lcField.setAccessible(true);

        // Before any call the field should be null (lazy initialization)
        assertNull("lifeCycleManager should be null before first call", lcField.get(context));

        // Act: obtain the manager for the first time
        LifeCycleManager manager1 = context.getLifeCycleManager();

        // Assert: the returned manager is non‑null and stored in the private field
        assertNotNull("First call should return a non‑null LifeCycleManager", manager1);
        assertSame("Field should now hold the same instance returned", manager1, lcField.get(context));

        // Act: obtain the manager a second time
        LifeCycleManager manager2 = context.getLifeCycleManager();

        // Assert: subsequent calls return the exact same instance (singleton per context)
        assertSame("Subsequent calls must return the same LifeCycleManager instance", manager1, manager2);
    }
}
