package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ContextAwareBase_getStatusManager_3_SBTest {

    @Test
    public void testGetStatusManager() {
        // Create the object under test
        ContextAwareBase base = new ContextAwareBase();

        // 1. When no context is set, getStatusManager() must return null
        assertNull("StatusManager should be null when context is not set", base.getStatusManager());

        // 2. Prepare mocks
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // 3. Set the mocked context
        base.setContext(mockContext);

        // 4. Now getStatusManager() should delegate to the context and return the mock
        StatusManager returned = base.getStatusManager();
        assertNotNull("StatusManager should not be null after context is set", returned);
        assertSame("Returned StatusManager must be the one provided by the context",
                mockStatusManager, returned);

        // Verify that the delegation actually happened
        verify(mockContext, times(1)).getStatusManager();
    }
}
