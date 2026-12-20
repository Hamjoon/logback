package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Fixed test for {@link ContextAwareImpl#getStatusManager()}.
 *
 * The original test failed because {@link ContextAwareImpl} does not have a
 * no‑argument constructor. It requires a {@link Context} and a name (Object)
 * as constructor parameters. By passing {@code null} for both arguments we
 * can still verify the behavior when no context is set and later inject a
 * mock context.
 */
public class ContextAwareImpl_getStatusManager_4_SBTest {

    @Test
    public void testGetStatusManager() {
        // 1. Create the object under test with no initial context.
        //    Passing null for both constructor arguments satisfies the required
        //    signature while keeping the internal context unset.
        ContextAwareImpl impl = new ContextAwareImpl(null, null);

        // When no context is set, getStatusManager() must return null.
        assertNull("StatusManager should be null when context is not set",
                impl.getStatusManager());

        // 2. Prepare mocks for Context and StatusManager.
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);

        // Define behavior: context.getStatusManager() returns the mock status manager.
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Set the mocked context into the impl.
        impl.setContext(mockContext);

        // 3. Now getStatusManager() should delegate to the context and return the mock.
        assertSame("StatusManager should be delegated from the context",
                mockStatusManager, impl.getStatusManager());

        // Verify that the context's getStatusManager() was indeed called.
        Mockito.verify(mockContext).getStatusManager();
    }
}
