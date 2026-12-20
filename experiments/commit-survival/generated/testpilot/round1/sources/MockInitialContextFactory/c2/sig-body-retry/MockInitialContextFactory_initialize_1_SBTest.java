package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.MockInitialContextFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;

public class MockInitialContextFactory_initialize_1_SBTest {

    @Test
    public void testInitialize() throws Exception {
        // Reset the static field 'mic' to null before the test (in case other tests have run)
        Field micField = MockInitialContextFactory.class.getDeclaredField("mic");
        micField.setAccessible(true);
        micField.set(null, null);
        assertNull("mic should be null before initialization", micField.get(null));

        // Invoke the method under test
        MockInitialContextFactory.initialize();

        // Verify that 'mic' has been set to a non‑null instance of MockInitialContext
        Object micInstance = micField.get(null);
        assertNotNull("mic should be non‑null after initialization", micInstance);

        // The inner class MockInitialContext is package‑private, so we load it via reflection.
        Class<?> mockInitialContextClass = Class.forName(
                "ch.qos.logback.core.testUtil.MockInitialContextFactory$MockInitialContext");

        assertThat("mic should be an instance of MockInitialContext",
                micInstance, Matchers.instanceOf(mockInitialContextClass));
    }
}
