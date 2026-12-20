package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ContextAwareImpl_getContext_3_SBTest {

    @Test
    public void testGetContext() {
        // Create a ContextAwareImpl with a dummy owner
        ContextAwareImpl contextAware = new ContextAwareImpl(new Object());

        // Initially the context should be null
        assertNull("Context should be null before it is set", contextAware.getContext());

        // Create a mock Context and set it
        Context mockContext = Mockito.mock(Context.class);
        contextAware.setContext(mockContext);

        // After setting, getContext should return the same instance
        assertSame("getContext should return the Context that was set", mockContext, contextAware.getContext());
    }
}
