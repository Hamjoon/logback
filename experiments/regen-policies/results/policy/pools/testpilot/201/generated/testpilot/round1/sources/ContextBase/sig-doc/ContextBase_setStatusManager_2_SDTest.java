package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ContextBase#setStatusManager(StatusManager)}.
 */
public class ContextBase_setStatusManager_2_SDTest {

    @Test
    public void testSetStatusManager() {
        // Create a fresh context – it is initialized with a non‑null BasicStatusManager
        ContextBase context = new ContextBase();
        assertNotNull("Context should have a default StatusManager", context.getStatusManager());

        // Replace it with a mock StatusManager and verify the replacement
        StatusManager mockManager = Mockito.mock(StatusManager.class);
        context.setStatusManager(mockManager);
        assertSame("The StatusManager should be replaced by the mock instance", mockManager, context.getStatusManager());

        // Verify that passing null is rejected with IllegalArgumentException
        try {
            context.setStatusManager(null);
            fail("Expected IllegalArgumentException when setting a null StatusManager");
        } catch (IllegalArgumentException expected) {
            // expected path – test passes
        }
    }
}
