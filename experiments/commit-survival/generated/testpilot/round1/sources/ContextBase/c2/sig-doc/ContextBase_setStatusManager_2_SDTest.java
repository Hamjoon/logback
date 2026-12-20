package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ContextBase_setStatusManager_2_SDTest {

    @Test
    public void testSetStatusManager() {
        // Create a fresh context – it should have a non‑null default StatusManager
        ContextBase context = new ContextBase();
        assertNotNull("Default StatusManager should not be null", context.getStatusManager());

        // Replace it with a mock StatusManager and verify the replacement
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        context.setStatusManager(mockStatusManager);
        assertSame("The StatusManager should be replaced by the mock instance",
                mockStatusManager, context.getStatusManager());

        // Verify that passing null is rejected with an IllegalArgumentException
        try {
            context.setStatusManager(null);
            fail("Expected IllegalArgumentException when setting a null StatusManager");
        } catch (IllegalArgumentException expected) {
            // Expected path – test passes
        }
    }
}
