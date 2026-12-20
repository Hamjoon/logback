package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ContextBase_getStatusManager_1_SBTest {

    @Test
    public void testGetStatusManager() {
        // Create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // The default StatusManager should be non‑null
        StatusManager defaultSm = context.getStatusManager();
        assertNotNull("Default StatusManager should not be null", defaultSm);

        // Repeated calls must return the same instance
        assertSame("Subsequent calls should return the same StatusManager instance",
                defaultSm, context.getStatusManager());

        // Replace the StatusManager with a mock and verify the change
        StatusManager mockSm = Mockito.mock(StatusManager.class);
        context.setStatusManager(mockSm);
        assertSame("After setting, getStatusManager should return the mock instance",
                mockSm, context.getStatusManager());
    }
}
