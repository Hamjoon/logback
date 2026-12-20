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
        // ContextAwareImpl requires a Context and an origin object in its constructor.
        // We start with a null context (allowed) and a dummy origin.
        ContextAwareImpl contextAware = new ContextAwareImpl(null, new Object());

        // 1. By default the context should be null (as we passed null to the constructor)
        assertNull("Context should be null before it is set", contextAware.getContext());

        // 2. Set a mock Context and verify that getContext returns the same instance
        Context mockContext = Mockito.mock(Context.class);
        contextAware.setContext(mockContext);
        assertSame("getContext should return the Context that was set", mockContext, contextAware.getContext());

        // 3. Changing the context should update the returned value
        Context anotherMock = Mockito.mock(Context.class);
        contextAware.setContext(anotherMock);
        assertSame("After resetting, getContext should return the new Context", anotherMock, contextAware.getContext());
    }
}
