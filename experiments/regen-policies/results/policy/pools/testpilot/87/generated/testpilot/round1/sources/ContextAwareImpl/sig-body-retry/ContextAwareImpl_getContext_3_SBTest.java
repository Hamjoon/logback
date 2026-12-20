package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Fixed test for {@link ContextAwareImpl#getContext()}.
 *
 * The original test attempted to use a constructor that does not exist.
 * {@link ContextAwareImpl} requires a {@link Context} and an owner object.
 * We pass {@code null} for the initial context so that the initial state
 * matches the expectation of the test (i.e., {@code getContext()} returns
 * {@code null} before a context is set). Afterwards we set a mock context
 * and verify that {@code getContext()} returns the same instance.
 */
public class ContextAwareImpl_getContext_3_SBTest {

    @Test
    public void testGetContext() {
        // Create a ContextAwareImpl with a dummy owner and a null initial context
        ContextAwareImpl contextAware = new ContextAwareImpl(null, new Object());

        // Initially the context should be null
        assertNull("Context should be null before it is set", contextAware.getContext());

        // Create a mock Context and set it
        Context mockContext = Mockito.mock(Context.class);
        contextAware.setContext(mockContext);

        // After setting, getContext should return the same instance
        assertSame("getContext should return the Context that was set", mockContext, contextAware.getContext());
    }
}
