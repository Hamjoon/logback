package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ContextBase#setStatusManager(StatusManager)}.
 */
public class ContextBase_setStatusManager_2_SBTest {

    @Test
    public void testSetStatusManager() {
        // Arrange
        ContextBase context = new ContextBase();
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);

        // Act: set a non‑null StatusManager
        context.setStatusManager(mockStatusManager);

        // Assert: the manager is stored and returned by getStatusManager()
        assertSame("The StatusManager set should be returned by getStatusManager()", 
                   mockStatusManager, context.getStatusManager());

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
