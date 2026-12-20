package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ContextAwareImpl_getStatusManager_4_SBTest {

    @Test
    public void testGetStatusManager() {
        // 1. Create the object under test with a null context (as required by the constructor)
        //    and an arbitrary origin object. This allows us to test the behaviour before a
        //    context is injected via setContext(...).
        ContextAwareImpl contextAware = new ContextAwareImpl(null, new Object());

        // When no context is set, getStatusManager() must return null
        assertNull("StatusManager should be null when context is not set", contextAware.getStatusManager());

        // 2. Prepare a mock Context that returns a mock StatusManager
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Inject the mock context
        contextAware.setContext(mockContext);

        // Verify that getStatusManager() now delegates to the context
        StatusManager returnedManager = contextAware.getStatusManager();
        assertNotNull("StatusManager should not be null after context is set", returnedManager);
        assertSame("Returned StatusManager should be the one provided by the context",
                mockStatusManager, returnedManager);

        // Verify interaction with the mock context
        verify(mockContext, times(1)).getStatusManager();
    }
}
