package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Fixed test for {@link ContextAwareImpl#getStatusManager()}.
 *
 * <p>The original test failed because {@code ContextAwareImpl} does not have a
 * no‑arg constructor and does not expose a {@code setStatusManager} method.
 * The class provides a constructor {@code ContextAwareImpl(Context, Object)} and
 * a protected {@code statusManager} field.  The test now uses the appropriate
 * constructor and manipulates the protected field directly (allowed because the
 * test resides in the same package).</p>
 */
public class ContextAwareImpl_getStatusManager_4_STest {

    @Test
    public void testGetStatusManager() {
        // 1. No context and no explicit status manager -> should return null
        ContextAwareImpl impl = new ContextAwareImpl(null, new Object());
        assertNull("StatusManager should be null when no context or explicit manager is set",
                impl.getStatusManager());

        // 2. Set a context that provides a StatusManager -> should return the context's manager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager contextStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(contextStatusManager);
        impl.setContext(mockContext);
        assertSame("StatusManager should be obtained from the context",
                contextStatusManager, impl.getStatusManager());

        // 3. Explicitly set a StatusManager (via protected field) -> should override the context's manager
        StatusManager explicitStatusManager = Mockito.mock(StatusManager.class);
        impl.statusManager = explicitStatusManager;   // direct access to protected field
        assertSame("Explicitly set StatusManager should take precedence",
                explicitStatusManager, impl.getStatusManager());
    }
}
