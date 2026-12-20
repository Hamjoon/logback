package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ContextBase#getStatusManager()}.
 */
public class ContextBase_getStatusManager_1_STest {

    @Test
    public void testGetStatusManager() {
        // Create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // The default StatusManager should be non‑null and the same on repeated calls
        StatusManager defaultMgr = context.getStatusManager();
        assertNotNull("Default StatusManager must not be null", defaultMgr);
        assertSame("Repeated calls must return the same instance", defaultMgr, context.getStatusManager());

        // Replace the StatusManager with a mock and verify the getter reflects the change
        StatusManager mockMgr = Mockito.mock(StatusManager.class);
        context.setStatusManager(mockMgr);
        StatusManager retrievedMgr = context.getStatusManager();

        assertSame("After setting, getter must return the mock instance", mockMgr, retrievedMgr);
        // Ensure the mock is indeed a StatusManager
        assertThat(retrievedMgr, instanceOf(StatusManager.class));
    }
}
