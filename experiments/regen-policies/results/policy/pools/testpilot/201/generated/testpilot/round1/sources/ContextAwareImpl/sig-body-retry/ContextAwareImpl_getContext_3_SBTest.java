package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ContextAwareImpl#getContext()}.
 */
public class ContextAwareImpl_getContext_3_SBTest {

    @Test
    public void testGetContext() {
        // Create the object under test using the constructor that requires a Context and a name.
        // Pass null for the initial Context so that the initial state matches the expectation of the test.
        ContextAwareImpl contextAware = new ContextAwareImpl(null, "test");

        // Initially the context should be null
        assertNull("Context should be null before it is set", contextAware.getContext());

        // Mock a Context and set it
        Context mockContext = Mockito.mock(Context.class);
        contextAware.setContext(mockContext);

        // After setting, getContext should return the same instance
        assertSame("getContext should return the Context that was set", mockContext, contextAware.getContext());
    }
}
