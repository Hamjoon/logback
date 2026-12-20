package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ContextAwareBase_getStatusManager_3_STest {

    @Test
    public void testGetStatusManager() {
        // 1. No context and no explicit StatusManager -> should return null
        ContextAwareBase baseNoContext = new ContextAwareBase();
        assertNull("Expected null when neither context nor status manager is set",
                baseNoContext.getStatusManager());

        // 2. Explicitly set a StatusManager -> should return the same instance
        StatusManager explicitSm = Mockito.mock(StatusManager.class);
        ContextAwareBase baseWithSm = new ContextAwareBase();
        baseWithSm.setStatusManager(explicitSm);
        assertSame("Expected the explicitly set StatusManager to be returned",
                explicitSm, baseWithSm.getStatusManager());

        // 3. Set a Context that provides a StatusManager, no explicit StatusManager -> should delegate to context
        StatusManager ctxSm = Mockito.mock(StatusManager.class);
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(ctxSm);
        ContextAwareBase baseWithContext = new ContextAwareBase();
        baseWithContext.setContext(mockContext);
        assertSame("Expected the StatusManager from the Context to be returned",
                ctxSm, baseWithContext.getStatusManager());

        // 4. Both Context and explicit StatusManager are set -> explicit StatusManager takes precedence
        StatusManager anotherExplicitSm = Mockito.mock(StatusManager.class);
        ContextAwareBase baseBothSet = new ContextAwareBase();
        baseBothSet.setContext(mockContext);
        baseBothSet.setStatusManager(anotherExplicitSm);
        assertSame("When both are set, the explicit StatusManager should win",
                anotherExplicitSm, baseBothSet.getStatusManager());
    }
}
