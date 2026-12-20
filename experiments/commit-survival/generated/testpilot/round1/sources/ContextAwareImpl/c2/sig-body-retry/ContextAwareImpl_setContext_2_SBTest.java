package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ContextAwareImpl;
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Fixed test for {@link ContextAwareImpl#setContext(Context)}.
 * The original test failed because {@link ContextAwareImpl} does not have a no‑arg
 * constructor; it requires a {@link Context} and a name.  We instantiate it with
 * a {@code null} context and a dummy name, which is sufficient for exercising the
 * {@code setContext} logic.
 */
public class ContextAwareImpl_setContext_2_SBTest {

    @Test
    public void testSetContext() {
        // create the object under test – use a dummy name; initial context can be null
        ContextAwareImpl impl = new ContextAwareImpl(null, "test");

        // first context – should be accepted
        Context ctx1 = Mockito.mock(Context.class);
        impl.setContext(ctx1);
        assertSame("Context should be stored after first setContext call", ctx1, impl.getContext());

        // setting the same instance again – should be a no‑op and not throw
        impl.setContext(ctx1);
        assertSame("Context should remain unchanged when the same instance is set again", ctx1, impl.getContext());

        // a different context – should cause IllegalStateException
        Context ctx2 = Mockito.mock(Context.class);
        try {
            impl.setContext(ctx2);
            fail("Expected IllegalStateException when setting a different Context after one has already been set");
        } catch (IllegalStateException e) {
            assertEquals("Exception message should match", "Context has been already set", e.getMessage());
        }
    }
}
