package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ContextBase#setStatusManager(StatusManager)}.
 */
public class ContextBase_setStatusManager_2_STest {

    @Test
    public void testSetStatusManager() {
        // Arrange: create a ContextBase and a mock StatusManager
        ContextBase context = new ContextBase();
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);

        // Act: set the mock status manager on the context
        context.setStatusManager(mockStatusManager);

        // Assert: the context returns the same status manager instance
        assertSame("Context should return the status manager that was set",
                mockStatusManager, context.getStatusManager());

        // Verify: the status manager received a call to setContext with this context
        // StatusManager implements ContextAware, so we cast the mock to that type for verification.
        Mockito.verify((ContextAware) mockStatusManager).setContext(context);
    }
}
