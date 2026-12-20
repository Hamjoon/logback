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
        // Create a fresh ContextBase instance.
        ContextBase context = new ContextBase();

        // By default a non‑null StatusManager should be provided.
        StatusManager defaultManager = context.getStatusManager();
        assertNotNull("Default StatusManager should not be null", defaultManager);

        // Replace the StatusManager with a mock and verify the getter returns it.
        StatusManager mockManager = Mockito.mock(StatusManager.class);
        context.setStatusManager(mockManager);
        assertSame("Getter should return the StatusManager that was set",
                mockManager, context.getStatusManager());
    }
}
