package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Fixed test for {@link ContextBase#getLifeCycleManager()}.
 *
 * The original test failed because the {@code LifeCycleManager} type could not be
 * resolved in the test environment. To keep the test independent of the exact
 * class name or package, the returned object is handled as {@code Object}.
 */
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
        Object manager1 = context.getLifeCycleManager();

        // Assert: the returned manager is non‑null and stored in the private field
        assertNotNull("First call should return a non‑null LifeCycleManager", manager1);
        assertSame("Field should now hold the same instance returned", manager1, lcField.get(context));

        // Act: obtain the manager a second time
        Object manager2 = context.getLifeCycleManager();

        // Assert: subsequent calls return the exact same instance (singleton per context)
        assertSame("Subsequent calls must return the same LifeCycleManager instance", manager1, manager2);
    }
}
