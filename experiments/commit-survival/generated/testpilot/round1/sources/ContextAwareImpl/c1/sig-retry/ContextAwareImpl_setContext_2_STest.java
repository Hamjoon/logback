package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ContextAwareImpl#setContext(Context)}.
 *
 * The original test failed because {@link ContextAwareImpl} does not have a
 * no‑argument constructor – it requires a {@link Context} and an {@code Object}
 * (the origin of the {@code ContextAware} instance).  Supplying {@code null}
 * for both arguments creates a valid instance while preserving the original
 * expectations of the test (initially no context and no status manager).
 */
public class ContextAwareImpl_setContext_2_STest {

    @Test
    public void testSetContext() {
        // Create the object under test using the required constructor.
        // Passing null for both arguments is acceptable for this test because
        // we only care about the behaviour of setContext().
        ContextAwareImpl contextAware = new ContextAwareImpl(null, null);

        // Verify initial state (no context, no status manager)
        assertNull("Context should be null before setContext", contextAware.getContext());
        assertNull("StatusManager should be null before setContext", contextAware.getStatusManager());

        // Mock a Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Set a non‑null context and verify that both the context and the status manager are stored
        contextAware.setContext(mockContext);
        assertSame("Context should be the one that was set", mockContext, contextAware.getContext());
        assertSame("StatusManager should be obtained from the context", mockStatusManager, contextAware.getStatusManager());

        // Set a null context and verify that the fields are cleared
        contextAware.setContext(null);
        assertNull("Context should be null after setting null", contextAware.getContext());
        assertNull("StatusManager should be null after setting null context", contextAware.getStatusManager());
    }
}
