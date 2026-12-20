package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link ContextAwareImpl#setContext(Context)}.
 *
 * The original test failed because {@link ContextAwareImpl} does not have a
 * no‑arg constructor – it requires a {@link Context} and an {@code Object}
 * (the origin).  The test now creates the instance with a valid constructor
 * call and then exercises {@code setContext(...)} with both a non‑null and a
 * null {@link Context}.
 */
public class ContextAwareImpl_setContext_2_STest {

    @Test
    public void testSetContext() {
        // Create a ContextAwareImpl instance using the required constructor.
        // We start with a null context because the test will set it explicitly.
        ContextAwareImpl impl = new ContextAwareImpl(null, new Object());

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
        assertSame("StatusManager should be obtained from the provided context",
                mockStatusManager, impl.getStatusManager());

        // ---- Test setting a null context ----
        impl.setContext(null);

        // Verify that both context and status manager are cleared
        assertNull("Context should be null after setting null", impl.getContext());
        assertNull("StatusManager should be null after setting null context", impl.getStatusManager());
    }
}
