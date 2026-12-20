package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ContextBase#start()}.
 */
public class ContextBase_start_12_STest {

    @Test
    public void testStart() {
        // Arrange: create a ContextBase and inject a mock StatusManager
        ContextBase context = new ContextBase();
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        context.setStatusManager(mockStatusManager);

        // Pre‑condition checks
        assertFalse("Context should not be started before start() is called", context.isStarted());
        assertNull("Context name should be null before start()", context.getName());

        // Act: start the context
        context.start();

        // Assert: the context is now started
        assertTrue("Context should be started after start()", context.isStarted());

        // Assert: the default context name is set if none was provided
        assertEquals("Context name should be set to the default after start()",
                CoreConstants.DEFAULT_CONTEXT_NAME, context.getName());

        // Assert: an InfoStatus with a message indicating the start was added to the StatusManager
        Mockito.verify(mockStatusManager).add(Mockito.argThat((Status status) ->
                status instanceof InfoStatus &&
                ((InfoStatus) status).getMessage() != null &&
                ((InfoStatus) status).getMessage().toLowerCase().contains("started")
        ));
    }
}
