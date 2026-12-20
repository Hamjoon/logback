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
 * no‑argument constructor – it requires a {@link Context} and an origin
 * object.  Supplying {@code null} for both arguments reproduces the original
 * scenario where the instance has no context initially, allowing the test
 * to verify the expected behaviour.
 */
public class ContextAwareImpl_getStatusManager_4_SBTest {

    @Test
    public void testGetStatusManager() {
        // Create the object under test with a null context (and null origin)
        ContextAwareImpl impl = new ContextAwareImpl(null, null);

        // When no context is set, getStatusManager() must return null
        assertNull("StatusManager should be null when context is null", impl.getStatusManager());

        // Prepare mocks
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Inject the mock context
        impl.setContext(mockContext);

        // Now getStatusManager() should delegate to the context's status manager
        assertSame("StatusManager should be the one provided by the context",
                mockStatusManager, impl.getStatusManager());
    }
}
