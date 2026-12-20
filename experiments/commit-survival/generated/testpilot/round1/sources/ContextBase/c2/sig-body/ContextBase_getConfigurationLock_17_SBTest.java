package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class ContextBase_getConfigurationLock_17_SBTest {

    @Test
    public void testGetConfigurationLock() throws Exception {
        // Arrange: create a ContextBase instance
        ContextBase context = new ContextBase();

        // Act: obtain the lock via the public method
        Object lockFromMethod = context.getConfigurationLock();

        // Use reflection to fetch the private field that backs the method
        Field lockField = ContextBase.class.getDeclaredField("configurationLock");
        lockField.setAccessible(true);
        Object lockFromField = lockField.get(context);

        // Assert: the lock should be non‑null and the same object
        assertNotNull("Configuration lock should not be null", lockFromMethod);
        assertSame("getConfigurationLock() must return the internal configurationLock instance",
                lockFromField, lockFromMethod);
    }
}
