package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ContextAwareImpl_setContext_2_STest {

    @Test
    public void testSetContext() {
        // Create a ContextAwareImpl instance
        ContextAwareImpl impl = new ContextAwareImpl();

        // ---- Test setting a non‑null context ----
        // Mock Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        // Stub the context to return the mocked StatusManager
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Invoke setContext with the mocked context
        impl.setContext(mockContext);

        // Verify that the context and status manager are correctly stored
        assertSame("Context should be set to the provided mock", mockContext, impl.getContext());
        assertSame("StatusManager should be obtained from the provided context", mockStatusManager, impl.getStatusManager());

        // ---- Test setting a null context ----
        impl.setContext(null);

        // Verify that both context and status manager are cleared
        assertNull("Context should be null after setting null", impl.getContext());
        assertNull("StatusManager should be null after setting null context", impl.getStatusManager());
    }
}
