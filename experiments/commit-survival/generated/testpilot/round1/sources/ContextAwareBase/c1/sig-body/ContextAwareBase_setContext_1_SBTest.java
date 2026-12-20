package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ContextAwareBase_setContext_1_SBTest {

    @Test
    public void testSetContext() {
        // Create a concrete instance of ContextAwareBase (it is not abstract)
        ContextAwareBase base = new ContextAwareBase() {};

        // Mock two different Context objects
        Context ctx1 = Mockito.mock(Context.class);
        Context ctx2 = Mockito.mock(Context.class);

        // First call should set the context without issue
        base.setContext(ctx1);
        assertSame("The context should be set to the first instance", ctx1, base.getContext());

        // Setting the same instance again must be a no‑op and must not throw
        base.setContext(ctx1);
        assertSame("The context should remain unchanged when the same instance is set again", ctx1, base.getContext());

        // Setting a different Context must raise IllegalStateException
        try {
            base.setContext(ctx2);
            fail("Expected IllegalStateException when setting a different Context");
        } catch (IllegalStateException e) {
            assertThat(e.getMessage(), Matchers.containsString("Context has been already set"));
        }
    }
}
