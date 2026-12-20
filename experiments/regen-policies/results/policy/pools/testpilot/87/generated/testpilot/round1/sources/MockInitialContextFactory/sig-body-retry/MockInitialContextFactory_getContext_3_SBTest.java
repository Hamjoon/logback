package ch.qos.logback.core.testUtil;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link MockInitialContextFactory#getContext()}.
 */
public class MockInitialContextFactory_getContext_3_SBTest {

    @Test
    public void testGetContext() throws Exception {
        // Obtain the context via the public API
        Object ctx = MockInitialContextFactory.getContext();

        // Basic sanity checks
        assertNotNull("getContext() should not return null", ctx);

        // The returned object must be an instance of the inner MockInitialContext class.
        // Instead of loading the class by name (which can be fragile), we inspect the
        // runtime class of the returned object.
        Class<?> actualType = ctx.getClass();
        assertEquals("Returned object should be a MockInitialContext",
                "MockInitialContext", actualType.getSimpleName());

        // Verify that the same instance is returned on subsequent calls
        Object ctx2 = MockInitialContextFactory.getContext();
        assertSame("Subsequent calls must return the same instance", ctx, ctx2);

        // Use reflection to obtain the private static field that holds the singleton
        Field micField = MockInitialContextFactory.class.getDeclaredField("mic");
        micField.setAccessible(true);
        Object micValue = micField.get(null); // static field, so null instance

        // The field should hold the same object that getContext() returns
        assertSame("The static field 'mic' must reference the same object returned by getContext()", micValue, ctx);
    }
}
