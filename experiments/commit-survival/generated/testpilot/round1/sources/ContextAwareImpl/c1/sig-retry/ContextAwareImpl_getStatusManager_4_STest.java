package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ContextAwareImpl_getStatusManager_4_STest {

    @Test
    public void testGetStatusManager() {
        // Arrange: create mocks
        Context mockContext = mock(Context.class);
        StatusManager contextStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(contextStatusManager);

        // Instance under test – the constructor of ContextAwareImpl requires a Context and a name.
        // We start with a null context (no delegation) and give it an arbitrary name.
        ContextAwareImpl cai = new ContextAwareImpl(null, "test");

        // 1. No context set → getStatusManager() should return null
        assertNull("StatusManager should be null when no context is set",
                cai.getStatusManager());

        // 2. Set a context → getStatusManager() should delegate to the context's StatusManager
        cai.setContext(mockContext);
        assertSame("StatusManager should be obtained from the context",
                contextStatusManager, cai.getStatusManager());

        // Verify that the context's getStatusManager() was invoked exactly once
        verify(mockContext, times(1)).getStatusManager();
    }
}
