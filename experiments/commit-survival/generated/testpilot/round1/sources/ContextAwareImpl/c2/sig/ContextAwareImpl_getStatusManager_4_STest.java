package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ContextAwareImpl_getStatusManager_4_STest {

    @Test
    public void testGetStatusManager() {
        // 1. No context and no explicit status manager -> should return null
        ContextAwareImpl impl = new ContextAwareImpl();
        assertNull("StatusManager should be null when no context or explicit manager is set", impl.getStatusManager());

        // 2. Set a context that provides a StatusManager -> should return the context's manager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager contextStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(contextStatusManager);
        impl.setContext(mockContext);
        assertSame("StatusManager should be obtained from the context", contextStatusManager, impl.getStatusManager());

        // 3. Explicitly set a StatusManager -> should override the context's manager
        StatusManager explicitStatusManager = Mockito.mock(StatusManager.class);
        impl.setStatusManager(explicitStatusManager);
        assertSame("Explicitly set StatusManager should take precedence", explicitStatusManager, impl.getStatusManager());
    }
}
