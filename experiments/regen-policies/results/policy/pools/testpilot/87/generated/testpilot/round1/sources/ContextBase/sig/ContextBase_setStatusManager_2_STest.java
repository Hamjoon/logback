package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link ContextBase#setStatusManager(StatusManager)}.
 */
public class ContextBase_setStatusManager_2_STest {

    @Test
    public void testSetStatusManager() {
        // Create a fresh ContextBase instance.
        ContextBase context = new ContextBase();

        // The default StatusManager should be non‑null.
        StatusManager defaultMgr = context.getStatusManager();
        assertNotNull("Default StatusManager should not be null", defaultMgr);

        // Replace it with a mock StatusManager.
        StatusManager firstMock = Mockito.mock(StatusManager.class);
        context.setStatusManager(firstMock);
        assertSame("The first mock should be returned by getStatusManager()", firstMock, context.getStatusManager());

        // Replace it again with a different mock.
        StatusManager secondMock = Mockito.mock(StatusManager.class);
        context.setStatusManager(secondMock);
        assertSame("The second mock should be returned after second set", secondMock, context.getStatusManager());

        // Ensure the previous mock is no longer the current manager.
        assertNotSame("The first mock should no longer be the current manager", firstMock, context.getStatusManager());
    }
}
