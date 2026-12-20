package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ContextBase_setStatusManager_2_SBTest {

    @Test
    public void testSetStatusManager() {
        ContextBase context = new ContextBase();

        // Verify that passing null throws IllegalArgumentException with the expected message
        try {
            context.setStatusManager(null);
            fail("Expected IllegalArgumentException when setting a null StatusManager");
        } catch (IllegalArgumentException e) {
            assertEquals("null StatusManager not allowed", e.getMessage());
        }

        // Verify that a non‑null StatusManager is stored and returned correctly
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        context.setStatusManager(mockStatusManager);
        assertSame("The StatusManager set should be the one returned by getStatusManager()", 
                   mockStatusManager, context.getStatusManager());
    }
}
