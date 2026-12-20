package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Fixed test for {@link ContextAwareImpl#setContext(Context)}.
 *
 * The original test failed because {@link ContextAwareImpl} does not have a
 * no‑argument constructor – it requires a {@link Context} and an {@code Object}
 * (the origin) to be supplied.  Supplying {@code null} for the initial context
 * allows the test to verify the behaviour of {@code setContext} without
 * interfering with the class under test.
 */
public class ContextAwareImpl_setContext_2_SBTest {

    @Test
    public void testSetContext() {
        // create the object under test – no initial context, origin can be the test instance
        ContextAwareImpl impl = new ContextAwareImpl(null, this);

        // first context – should be accepted
        Context ctx1 = Mockito.mock(Context.class);
        impl.setContext(ctx1);
        assertSame("The context should be stored after first setContext call", ctx1, impl.getContext());

        // setting the same instance again – should be a no‑op, not an exception
        impl.setContext(ctx1);
        assertSame("Re‑setting the same context must leave the stored context unchanged", ctx1, impl.getContext());

        // a different context – must trigger IllegalStateException
        Context ctx2 = Mockito.mock(Context.class);
        try {
            impl.setContext(ctx2);
            fail("Expected IllegalStateException when setting a different Context after one has already been set");
        } catch (IllegalStateException e) {
            assertEquals("Context has been already set", e.getMessage());
        }
    }
}
