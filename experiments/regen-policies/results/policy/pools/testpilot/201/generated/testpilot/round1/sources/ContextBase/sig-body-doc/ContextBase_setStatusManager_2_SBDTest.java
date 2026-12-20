package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ContextBase#setStatusManager(StatusManager)}.
 */
public class ContextBase_setStatusManager_2_SBDTest {

    @Test
    public void testSetStatusManager() {
        // Arrange: create a fresh ContextBase instance
        ContextBase context = new ContextBase();

        // Verify that the default StatusManager is non‑null
        assertNotNull("Default StatusManager should not be null", context.getStatusManager());

        // Act: set a mock StatusManager
        StatusManager mockSm = Mockito.mock(StatusManager.class);
        context.setStatusManager(mockSm);

        // Assert: the context now returns the mock instance
        assertSame("Context should return the StatusManager that was set", mockSm, context.getStatusManager());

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
