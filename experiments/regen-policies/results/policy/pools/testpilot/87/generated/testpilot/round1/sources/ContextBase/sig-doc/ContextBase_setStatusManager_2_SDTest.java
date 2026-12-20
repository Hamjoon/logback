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
        // Create a fresh context; it should have a non‑null default StatusManager.
        ContextBase context = new ContextBase();
        assertNotNull("Default StatusManager should not be null", context.getStatusManager());

        // Replace the default with a mock and verify the replacement.
        StatusManager mockManager = Mockito.mock(StatusManager.class);
        context.setStatusManager(mockManager);
        assertSame("The StatusManager should be replaced by the mock instance",
                mockManager, context.getStatusManager());

        // Attempt to set a null StatusManager – should throw IllegalArgumentException.
        try {
            context.setStatusManager(null);
            fail("Expected IllegalArgumentException when setting a null StatusManager");
        } catch (IllegalArgumentException expected) {
            // expected path
        }

        // After the exception, the previously set mock should still be the active manager.
        assertSame("StatusManager should remain unchanged after failed null set",
                mockManager, context.getStatusManager());
    }
}
