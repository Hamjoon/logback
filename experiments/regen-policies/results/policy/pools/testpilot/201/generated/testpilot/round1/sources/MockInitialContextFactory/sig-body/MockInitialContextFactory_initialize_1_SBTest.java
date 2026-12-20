package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.MockInitialContextFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the {@code MockInitialContextFactory.initialize()} method.
 * The method should create a {@code MockInitialContext} instance and store it
 * in the private static field {@code mic}. This test uses reflection to
 * verify the side‑effect.
 */
public class MockInitialContextFactory_initialize_1_SBTest {

    @Test
    public void testInitialize() throws Exception {
        // -----------------------------------------------------------------
        // Arrange: make sure the static field "mic" is cleared before the test.
        // -----------------------------------------------------------------
        Field micField = MockInitialContextFactory.class.getDeclaredField("mic");
        micField.setAccessible(true);
        micField.set(null, null); // static field, instance argument is ignored

        // -----------------------------------------------------------------
        // Act: invoke the method under test.
        // -----------------------------------------------------------------
        MockInitialContextFactory.initialize();

        // -----------------------------------------------------------------
        // Assert: the private static field "mic" must now hold a non‑null
        // MockInitialContext instance.
        // -----------------------------------------------------------------
        Object micValue = micField.get(null);
        assertNotNull("MockInitialContextFactory.initialize() should set mic", micValue);
        assertEquals("mic should be an instance of MockInitialContext",
                "ch.qos.logback.core.testUtil.MockInitialContext",
                micValue.getClass().getName());

        // -----------------------------------------------------------------
        // Additional sanity check: calling initialize() again must not throw
        // and must leave the field unchanged (still non‑null).
        // -----------------------------------------------------------------
        MockInitialContextFactory.initialize();
        Object micAfterSecondCall = micField.get(null);
        assertSame("Second call to initialize() should not replace the existing instance",
                micValue, micAfterSecondCall);
    }
}
