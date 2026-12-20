package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.MockInitialContextFactory;
import ch.qos.logback.core.testUtil.MockInitialContext;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class MockInitialContextFactory_initialize_1_SBTest {

    @Test
    public void testInitialize() throws Exception {
        // Obtain the private static field 'mic' from MockInitialContextFactory
        Field micField = MockInitialContextFactory.class.getDeclaredField("mic");
        micField.setAccessible(true);

        // Ensure a clean state before the test
        micField.set(null, null);
        assertNull("Pre‑condition: mic should be null before initialization", micField.get(null));

        // Call the method under test
        MockInitialContextFactory.initialize();

        // Verify that the static field has been populated
        Object micInstance = micField.get(null);
        assertNotNull("mic should be initialized and not null after initialize()", micInstance);
        assertTrue("mic should be an instance of MockInitialContext",
                micInstance instanceof MockInitialContext);
    }
}
