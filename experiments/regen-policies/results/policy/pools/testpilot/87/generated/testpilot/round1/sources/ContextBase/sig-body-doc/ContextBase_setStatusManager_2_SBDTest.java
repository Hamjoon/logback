package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ContextBase_setStatusManager_2_SBDTest {

    @Test
    public void testSetStatusManager() {
        // Arrange
        ContextBase context = new ContextBase();
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);

        // Act: set a non‑null StatusManager
        context.setStatusManager(mockStatusManager);

        // Assert: the manager is stored and returned correctly
        assertSame("The StatusManager should be the one that was set", mockStatusManager, context.getStatusManager());

        // Act & Assert: setting a null StatusManager must throw IllegalArgumentException
        try {
            context.setStatusManager(null);
            fail("Expected IllegalArgumentException when setting a null StatusManager");
        } catch (IllegalArgumentException e) {
            // expected exception – optionally verify the message
            assertEquals("null StatusManager not allowed", e.getMessage());
        }
    }
}
