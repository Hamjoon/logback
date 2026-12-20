package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ContextBase#getStatusManager()}.
 */
public class ContextBase_getStatusManager_1_SBTest {

    @Test
    public void testGetStatusManager() {
        // Create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // The default StatusManager should be non‑null and of the correct type
        StatusManager defaultSm = context.getStatusManager();
        assertNotNull("Default StatusManager should not be null", defaultSm);
        assertTrue("Default StatusManager should implement StatusManager",
                defaultSm instanceof StatusManager);

        // Subsequent calls must return the same instance (singleton per context)
        assertSame("Repeated calls must return the same StatusManager instance",
                defaultSm, context.getStatusManager());

        // Replace the StatusManager with a mock and verify the getter reflects the change
        StatusManager mockSm = Mockito.mock(StatusManager.class);
        context.setStatusManager(mockSm);
        assertSame("Getter should return the mock StatusManager after replacement",
                mockSm, context.getStatusManager());
    }
}
