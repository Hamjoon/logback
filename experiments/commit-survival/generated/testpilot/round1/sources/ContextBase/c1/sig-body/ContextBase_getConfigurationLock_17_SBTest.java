package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Test for {@link ContextBase#getConfigurationLock()}.
 * Verifies that the method returns a non‑null lock object,
 * that repeated invocations return the same instance,
 * and that the returned object is the exact same instance
 * stored in the private {@code configurationLock} field.
 */
public class ContextBase_getConfigurationLock_17_SBTest {

    @Test
    public void testGetConfigurationLock() throws Exception {
        // Arrange: create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // Act: obtain the lock via the public accessor
        Object lockViaGetter1 = context.getConfigurationLock();
        Object lockViaGetter2 = context.getConfigurationLock();

        // Assert: the lock is not null and the same object is returned each time
        assertNotNull("Configuration lock should not be null", lockViaGetter1);
        assertSame("Subsequent calls must return the same lock instance",
                lockViaGetter1, lockViaGetter2);

        // Use reflection to fetch the private field and compare it with the getter result
        Field lockField = ContextBase.class.getDeclaredField("configurationLock");
        lockField.setAccessible(true);
        Object lockViaReflection = lockField.get(context);

        assertSame("Getter should return the exact instance stored in the private field",
                lockViaReflection, lockViaGetter1);
    }
}
