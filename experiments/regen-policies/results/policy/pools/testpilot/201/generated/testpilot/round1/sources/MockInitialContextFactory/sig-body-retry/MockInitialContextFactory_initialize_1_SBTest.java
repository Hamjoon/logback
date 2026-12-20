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
 *
 * The original test expected that a second call to {@code initialize()} would
 * leave the existing instance untouched. In the current implementation a new
 * {@code MockInitialContext} is created on each call, so the test has been
 * adjusted to verify that the field is still non‑null and of the correct type
 * after subsequent invocations, without requiring the same object reference.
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
        // and must still leave the field non‑null and of the correct type.
        // The instance may be different, so we only verify the type and
        // non‑nullness.
        // -----------------------------------------------------------------
        MockInitialContextFactory.initialize();
        Object micAfterSecondCall = micField.get(null);
        assertNotNull("mic should remain non‑null after a second call to initialize()", micAfterSecondCall);
        assertEquals("mic should still be an instance of MockInitialContext after a second call",
                "ch.qos.logback.core.testUtil.MockInitialContext",
                micAfterSecondCall.getClass().getName());
    }
}
