package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.MockInitialContextFactory;
import ch.qos.logback.core.testUtil.MockInitialContext;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Test class for {@link MockInitialContextFactory#initialize()}.
 * <p>
 * The test verifies that the static {@code mic} field of {@code MockInitialContextFactory}
 * is populated with a non‑null {@link MockInitialContext} instance after the call to
 * {@code initialize()}.
 * </p>
 */
public class MockInitialContextFactory_initialize_1_SBTest {

    @Test
    public void testInitialize() throws Exception {
        // -----------------------------------------------------------------
        // 1. Ensure the static field 'mic' is cleared before the test runs.
        // -----------------------------------------------------------------
        Field micField = MockInitialContextFactory.class.getDeclaredField("mic");
        micField.setAccessible(true);
        micField.set(null, null); // static field, so target object is null

        // -----------------------------------------------------------------
        // 2. Invoke the method under test.
        // -----------------------------------------------------------------
        MockInitialContextFactory.initialize();

        // -----------------------------------------------------------------
        // 3. Retrieve the value of the static field after initialization.
        // -----------------------------------------------------------------
        Object micValue = micField.get(null);

        // -----------------------------------------------------------------
        // 4. Assertions.
        // -----------------------------------------------------------------
        assertNotNull("MockInitialContextFactory.mic should be non‑null after initialize()", micValue);
        assertTrue("MockInitialContextFactory.mic should be an instance of MockInitialContext",
                micValue instanceof MockInitialContext);
    }
}
