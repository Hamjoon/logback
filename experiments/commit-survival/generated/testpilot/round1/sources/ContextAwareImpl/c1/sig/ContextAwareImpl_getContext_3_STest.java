package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ContextAwareImpl#getContext()}.
 */
public class ContextAwareImpl_getContext_3_STest {

    @Test
    public void testGetContext() {
        // Create the object under test
        ContextAwareImpl impl = new ContextAwareImpl();

        // 1. By default the context should be null
        assertNull("Context should be null before it is set", impl.getContext());

        // 2. Set a mock Context and verify that getContext returns the same instance
        Context mockContext = Mockito.mock(Context.class);
        impl.setContext(mockContext);
        assertSame("Context returned by getContext() should be the one that was set", mockContext, impl.getContext());
    }
}
