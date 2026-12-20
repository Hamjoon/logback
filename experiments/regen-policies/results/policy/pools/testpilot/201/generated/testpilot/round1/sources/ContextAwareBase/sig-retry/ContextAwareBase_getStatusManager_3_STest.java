package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ContextAwareBase_getStatusManager_3_STest {

    /**
     * Subclass that exposes the protected {@code setStatusManager} method as public
     * so the test can set an explicit {@link StatusManager}.
     */
    private static class TestableContextAwareBase extends ContextAwareBase {
        public void setStatusManagerPublic(StatusManager statusManager) {
            super.setStatusManager(statusManager);
        }
    }

    @Test
    public void testGetStatusManager() {
        // ----- Mocks ---------------------------------------------------------
        StatusManager ctxStatusManager = Mockito.mock(StatusManager.class);
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(ctxStatusManager);

        StatusManager explicitStatusManager = Mockito.mock(StatusManager.class);

        // ----- Instance under test -------------------------------------------
        TestableContextAwareBase base = new TestableContextAwareBase();

        // 1. No context or explicit manager set → null
        assertNull("StatusManager should be null before any configuration",
                base.getStatusManager());

        // 2. Set a Context → should delegate to the Context's StatusManager
        base.setContext(mockContext);
        assertSame("StatusManager should be obtained from the Context",
                ctxStatusManager, base.getStatusManager());

        // 3. Set an explicit StatusManager → should override the Context's manager
        base.setStatusManagerPublic(explicitStatusManager);
        assertSame("Explicitly set StatusManager should take precedence",
                explicitStatusManager, base.getStatusManager());

        // Verify that after an explicit manager is set, the Context is no longer consulted
        Mockito.verify(mockContext, Mockito.times(1)).getStatusManager(); // only the first call
    }
}
