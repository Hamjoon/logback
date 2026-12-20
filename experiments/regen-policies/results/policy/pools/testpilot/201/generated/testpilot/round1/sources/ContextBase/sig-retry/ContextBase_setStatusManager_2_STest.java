package ch.qos.logback.core;

import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ContextBase#setStatusManager(StatusManager)}.
 */
public class ContextBase_setStatusManager_2_STest {

    @Test
    public void testSetStatusManager() {
        // Arrange
        ContextBase context = new ContextBase();
        StatusManager mockManager = Mockito.mock(StatusManager.class);

        // Act – set a non‑null manager
        context.setStatusManager(mockManager);

        // Assert – the same instance should be returned by getStatusManager()
        assertSame("Context should return the manager that was set", mockManager, context.getStatusManager());

        // Act – set a null manager (the contract is to fall back to a default manager)
        context.setStatusManager(null);

        // Assert – a new BasicStatusManager should be created and returned
        StatusManager fallbackManager = context.getStatusManager();
        assertNotNull("Fallback manager must not be null", fallbackManager);
        assertNotSame("Fallback manager must be different from the previously set mock", mockManager, fallbackManager);
        // Verify that the fallback manager's class name matches BasicStatusManager without importing it
        assertEquals("Fallback manager should be an instance of BasicStatusManager",
                "BasicStatusManager", fallbackManager.getClass().getSimpleName());
    }
}
