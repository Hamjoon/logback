package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ContextAwareBase_getStatusManager_3_STest {

    @Test
    public void testGetStatusManager() {
        // 1. No context and no explicit StatusManager -> should return null
        ContextAwareBase baseNoContext = new ContextAwareBase();
        assertNull("When neither context nor explicit StatusManager is set, getStatusManager() should return null",
                baseNoContext.getStatusManager());

        // 2. Explicitly set a StatusManager -> should be returned
        ContextAwareBase baseWithExplicit = new ContextAwareBase();
        StatusManager explicitManager = Mockito.mock(StatusManager.class);
        baseWithExplicit.setStatusManager(explicitManager);
        assertSame("Explicitly set StatusManager must be returned by getStatusManager()",
                explicitManager, baseWithExplicit.getStatusManager());

        // 3. Set a Context that provides its own StatusManager (no explicit manager) -> should return the Context's manager
        ContextAwareBase baseWithContext = new ContextAwareBase();
        Context mockContext = Mockito.mock(Context.class);
        StatusManager contextManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(contextManager);
        baseWithContext.setContext(mockContext);
        assertSame("When only a Context is set, getStatusManager() should return the Context's StatusManager",
                contextManager, baseWithContext.getStatusManager());

        // 4. Both explicit StatusManager and Context are set -> explicit manager takes precedence
        ContextAwareBase baseBoth = new ContextAwareBase();
        baseBoth.setStatusManager(explicitManager);
        baseBoth.setContext(mockContext);
        assertSame("Explicit StatusManager should override the Context's StatusManager",
                explicitManager, baseBoth.getStatusManager());
    }
}
