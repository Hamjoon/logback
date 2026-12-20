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

        StatusManager explicitStatusManager = mock(StatusManager.class);

        // Instance under test
        ContextAwareImpl cai = new ContextAwareImpl();

        // 1. No context and no explicit status manager -> null
        assertNull("StatusManager should be null when neither context nor explicit manager is set",
                cai.getStatusManager());

        // 2. Set context only -> should delegate to context's StatusManager
        cai.setContext(mockContext);
        assertSame("StatusManager should be obtained from the context",
                contextStatusManager, cai.getStatusManager());

        // 3. Set an explicit StatusManager -> should return the explicit one, overriding context
        cai.setStatusManager(explicitStatusManager);
        assertSame("Explicitly set StatusManager should take precedence over context's manager",
                explicitStatusManager, cai.getStatusManager());

        // Verify that context.getStatusManager() was called exactly once (the first time)
        verify(mockContext, times(1)).getStatusManager();
    }
}
