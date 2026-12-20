package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ContextBase_setStatusManager_2_SDTest {

    @Test
    public void testSetStatusManager() {
        // Create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // Verify that a default StatusManager is present (not null)
        assertNotNull("Default StatusManager should not be null", context.getStatusManager());

        // Replace it with a mock StatusManager
        StatusManager mockManager = Mockito.mock(StatusManager.class);
        context.setStatusManager(mockManager);

        // The getter should now return the mock we set
        assertSame("StatusManager should be replaced by the mock instance", mockManager, context.getStatusManager());

        // Setting a null StatusManager must throw IllegalArgumentException
        try {
            context.setStatusManager(null);
            fail("Expected IllegalArgumentException when setting a null StatusManager");
        } catch (IllegalArgumentException expected) {
            // Expected path – test passes
        }
    }
}
