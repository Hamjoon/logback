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
    public void testSetContext() {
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

        // Set a null context and verify that fields are cleared
        base.setContext(null);
        assertNull("Context should be cleared when null is passed", base.getContext());
        assertNull("StatusManager should be cleared when context is null", base.getStatusManager());
    }
}
