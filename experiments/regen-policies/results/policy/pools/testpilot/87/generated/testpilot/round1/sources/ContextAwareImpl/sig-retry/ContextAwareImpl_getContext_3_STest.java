package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ContextAwareImpl#getContext()}.
 */
public class ContextAwareImpl_getContext_3_STest {

    @Test
    public void testGetContext() {
        // 1. Create the object under test with a null Context (the constructor requires a Context argument).
        ContextAwareImpl impl = new ContextAwareImpl(null, "test");

        // Verify that the context is initially null.
        assertNull("Context should be null before it is set", impl.getContext());

        // 2. Set a mock Context and verify that getContext returns the same instance.
        Context mockContext = Mockito.mock(Context.class);
        impl.setContext(mockContext);
        assertSame("getContext should return the Context that was set", mockContext, impl.getContext());
    }
}
