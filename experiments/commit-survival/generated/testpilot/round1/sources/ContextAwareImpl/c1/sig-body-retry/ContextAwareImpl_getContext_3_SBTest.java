package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Fixed test for {@link ContextAwareImpl#getContext()}.
 * The original test failed because {@link ContextAwareImpl} does not have a no‑arg constructor.
 * It requires a {@link Context} and an origin {@code Object}. We instantiate it with a
 * {@code null} context and the test instance itself as the origin.
 */
public class ContextAwareImpl_getContext_3_SBTest {

    @Test
    public void testGetContext() {
        // Create an instance of ContextAwareImpl with a null context and this test instance as origin
        ContextAwareImpl impl = new ContextAwareImpl(null, this);

        // Initially the context should be null
        assertNull("Context should be null before it is set", impl.getContext());

        // Mock a Context and assign it to the impl
        Context mockContext = Mockito.mock(Context.class);
        impl.setContext(mockContext);

        // After setting, getContext should return the same instance
        assertSame("getContext should return the context that was set", mockContext, impl.getContext());
    }
}
