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

        // Act & Assert – passing null must throw IllegalArgumentException
        try {
            context.setStatusManager(null);
            fail("Expected IllegalArgumentException when status manager is null");
        } catch (IllegalArgumentException e) {
            // expected exception
        }

        // Act – set a non‑null StatusManager
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        context.setStatusManager(mockStatusManager);

        // Assert – the internal status manager reference is updated
        assertSame("The status manager set should be returned by getStatusManager()", 
                   mockStatusManager, context.getStatusManager());
    }
}
