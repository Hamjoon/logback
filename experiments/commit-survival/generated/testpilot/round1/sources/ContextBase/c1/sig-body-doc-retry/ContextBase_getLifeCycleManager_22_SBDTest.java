package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link ContextBase#getLifeCycleManager()}.
 */
public class ContextBase_getLifeCycleManager_22_SBDTest {

    @Test
    public void testGetLifeCycleManager() throws Exception {
        // Arrange: create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // Use reflection to access the private 'lifeCycleManager' field
        Field lcField = ContextBase.class.getDeclaredField("lifeCycleManager");
        lcField.setAccessible(true);

        // Pre‑condition: the field should be null before any call
        assertNull("lifeCycleManager should be null before first call", lcField.get(context));

        // Act: obtain the manager for the first time
        Object first = context.getLifeCycleManager();

        // Assert: the returned manager is not null and the private field is now set
        assertNotNull("First call should return a non‑null LifeCycleManager", first);
        assertSame("Private field should now reference the returned manager", first, lcField.get(context));

        // Act: obtain the manager a second time
        Object second = context.getLifeCycleManager();

        // Assert: the same instance is returned on subsequent calls
        assertSame("Subsequent calls must return the same LifeCycleManager instance", first, second);
        assertSame("Private field should still reference the same manager", first, lcField.get(context));
    }
}
