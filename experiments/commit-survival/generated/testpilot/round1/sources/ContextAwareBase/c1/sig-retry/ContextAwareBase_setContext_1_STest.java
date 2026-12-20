package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ContextAwareBase#setContext(Context)}.
 */
public class ContextAwareBase_setContext_1_STest {

    @Test
    public void testSetContextSuccess() {
        // Create a concrete instance of ContextAwareBase (it is not abstract)
        ContextAwareBase base = new ContextAwareBase();

        // Mock a Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Set a non‑null context and verify propagation
        base.setContext(mockContext);
        assertSame("Context should be stored", mockContext, base.getContext());
        assertSame("StatusManager should be obtained from the context", mockStatusManager, base.getStatusManager());
        Mockito.verify(mockContext, Mockito.times(1)).getStatusManager();
    }

    @Test
    public void testSetContextAlreadySetThrows() {
        // First instance with a context already set
        ContextAwareBase base = new ContextAwareBase();

        Context firstContext = Mockito.mock(Context.class);
        Mockito.when(firstContext.getStatusManager()).thenReturn(Mockito.mock(StatusManager.class));
        base.setContext(firstContext);

        // Attempt to set a second (different) context – should throw IllegalStateException
        Context secondContext = Mockito.mock(Context.class);
        try {
            base.setContext(secondContext);
            fail("Expected IllegalStateException when setting context a second time");
        } catch (IllegalStateException e) {
            // expected exception
        }

        // Ensure the original context is still intact
        assertSame("Original context should remain unchanged", firstContext, base.getContext());
    }
}
