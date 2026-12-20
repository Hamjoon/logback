package ch.qos.logback.core;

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

        // The default StatusManager should be non‑null and of the expected type
        StatusManager defaultSm = context.getStatusManager();
        assertNotNull("Default StatusManager should not be null", defaultSm);

        // Verify that the default implementation is the one supplied by Logback.
        // We avoid a direct reference to BasicStatusManager to keep the test
        // independent of the concrete class name resolution.
        String expectedSimpleName = "BasicStatusManager";
        assertEquals("Default StatusManager should be an instance of " + expectedSimpleName,
                expectedSimpleName,
                defaultSm.getClass().getSimpleName());

        // Verify that repeated calls return the same instance (no accidental recreation)
        assertSame("Subsequent calls must return the same StatusManager instance",
                defaultSm, context.getStatusManager());

        // Replace the StatusManager with a mock and verify the getter reflects the change
        StatusManager mockSm = Mockito.mock(StatusManager.class);
        context.setStatusManager(mockSm);
        StatusManager retrievedSm = context.getStatusManager();

        assertSame("After setting a custom StatusManager, getter should return that instance",
                mockSm, retrievedSm);
    }
}
