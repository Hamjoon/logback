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
        // Create a mock Context that will be passed to the constructor
        Context mockContext = Mockito.mock(Context.class);
        // An arbitrary origin object required by the constructor
        Object origin = new Object();

        // 1. Construct the object under test with the mock context
        ContextAwareImpl impl = new ContextAwareImpl(mockContext, origin);

        // 2. By default (i.e., after construction) the context should be the one supplied
        assertSame("Context should be the one supplied to the constructor", mockContext, impl.getContext());

        // 3. Set a different mock Context and verify that getContext returns the new instance
        Context anotherMockContext = Mockito.mock(Context.class);
        impl.setContext(anotherMockContext);
        assertSame("Context returned by getContext() should be the one that was set", anotherMockContext, impl.getContext());
    }
}
