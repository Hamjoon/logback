package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ContextAwareImpl#setContext(Context)}.
 */
public class ContextAwareImpl_setContext_2_SBTest {

    @Test
    public void testSetContext() {
        // create the object under test with no initial context
        // the second argument is the origin (any non‑null object is acceptable)
        ContextAwareImpl contextAware = new ContextAwareImpl(null, new Object());

        // first context – should be accepted
        Context firstContext = Mockito.mock(Context.class);
        contextAware.setContext(firstContext);
        assertSame("The context should be stored after first setContext call",
                firstContext, contextAware.getContext());

        // setting the same instance again – should be a no‑op and not throw
        contextAware.setContext(firstContext);
        assertSame("The stored context must remain unchanged when the same instance is set again",
                firstContext, contextAware.getContext());

        // a different context – must cause IllegalStateException
        Context secondContext = Mockito.mock(Context.class);
        try {
            contextAware.setContext(secondContext);
            fail("Expected IllegalStateException when trying to set a different Context after one has already been set");
        } catch (IllegalStateException e) {
            assertEquals("Context has been already set", e.getMessage());
        }
    }
}
