package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ContextAwareBase_getStatusManager_3_SBTest {

    @Test
    public void testGetStatusManager() {
        // Create the object under test
        ContextAwareBase base = new ContextAwareBase();

        // When no Context has been set, the method must return null
        assertNull("StatusManager should be null when context is not set", base.getStatusManager());

        // Prepare mocks for Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Attach the mocked Context to the base instance
        base.setContext(mockContext);

        // Now getStatusManager() should delegate to the Context and return the mock
        StatusManager returned = base.getStatusManager();
        assertNotNull("StatusManager should not be null after context is set", returned);
        assertSame("Returned StatusManager should be the one provided by Context",
                mockStatusManager, returned);
    }
}
