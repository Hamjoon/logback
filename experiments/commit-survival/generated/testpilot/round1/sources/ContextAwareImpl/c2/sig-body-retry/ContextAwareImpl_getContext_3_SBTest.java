package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ContextAwareImpl_getContext_3_SBTest {

    @Test
    public void testGetContext() {
        // Create the object under test with a null initial context.
        // The second argument is the origin object required by the constructor;
        // it can be any non‑null object (e.g., a new Object()).
        ContextAwareImpl impl = new ContextAwareImpl(null, new Object());

        // Verify that the initial context is null
        assertNull("Context should be null before being set", impl.getContext());

        // Create a mock Context and set it
        Context mockContext = Mockito.mock(Context.class);
        impl.setContext(mockContext);

        // Verify that getContext returns the same instance that was set
        assertSame("getContext should return the Context that was set", mockContext, impl.getContext());
    }
}
