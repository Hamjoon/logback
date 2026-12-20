package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

/**
 * Fixed version of the original test. The original {@link ContextAwareBase}
 * implementation does not expose a public {@code setStatusManager} method.
 * To be able to set an explicit {@link StatusManager} we use a small
 * test‑specific subclass that makes the protected {@code statusManager}
 * field writable.
 */
public class ContextAwareBase_getStatusManager_3_STest {

    /**
     * Test subclass that gives us write access to the {@code statusManager}
     * field of {@link ContextAwareBase}. The field is {@code protected} in
     * the Logback source, therefore we can assign to it directly.
     */
    private static class TestableContextAwareBase extends ContextAwareBase {
        /** expose a public setter for the protected field */
        public void setExplicitStatusManager(StatusManager sm) {
            this.statusManager = sm;
        }
    }

    @Test
    public void testGetStatusManager() {
        // 1. No context and no explicit StatusManager -> should return null
        ContextAwareBase baseNoContext = new ContextAwareBase();
        assertNull(
                "When neither context nor explicit StatusManager is set, getStatusManager() should return null",
                baseNoContext.getStatusManager());

        // 2. Explicitly set a StatusManager -> should be returned
        TestableContextAwareBase baseWithExplicit = new TestableContextAwareBase();
        StatusManager explicitManager = Mockito.mock(StatusManager.class);
        baseWithExplicit.setExplicitStatusManager(explicitManager);
        assertSame(
                "Explicitly set StatusManager must be returned by getStatusManager()",
                explicitManager,
                baseWithExplicit.getStatusManager());

        // 3. Set a Context that provides its own StatusManager (no explicit manager) -> should return the Context's manager
        TestableContextAwareBase baseWithContext = new TestableContextAwareBase();
        Context mockContext = Mockito.mock(Context.class);
        StatusManager contextManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(contextManager);
        baseWithContext.setContext(mockContext);
        assertSame(
                "When only a Context is set, getStatusManager() should return the Context's StatusManager",
                contextManager,
                baseWithContext.getStatusManager());

        // 4. Both explicit StatusManager and Context are set -> explicit manager takes precedence
        TestableContextAwareBase baseBoth = new TestableContextAwareBase();
        baseBoth.setExplicitStatusManager(explicitManager);
        baseBoth.setContext(mockContext);
        assertSame(
                "Explicit StatusManager should override the Context's StatusManager",
                explicitManager,
                baseBoth.getStatusManager());
    }
}
