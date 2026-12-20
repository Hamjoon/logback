package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ContextAwareBase_setContext_1_SBTest {

    @Test
    public void testSetContext() {
        // Create a concrete instance of the abstract ContextAwareBase
        ContextAwareBase base = new ContextAwareBase() {};

        // Mock two different Context instances
        Context ctx1 = Mockito.mock(Context.class);
        Context ctx2 = Mockito.mock(Context.class);

        // First call should set the context
        base.setContext(ctx1);
        assertSame("Context should be set to ctx1", ctx1, base.getContext());

        // Setting the same context again must be a no‑op and must not throw
        base.setContext(ctx1);
        assertSame("Context should remain ctx1 after re‑setting the same instance", ctx1, base.getContext());

        // Setting a different context must throw IllegalStateException
        IllegalStateException thrown = assertThrows(
                IllegalStateException.class,
                () -> base.setContext(ctx2)
        );
        assertEquals("Exception message must match", "Context has been already set", thrown.getMessage());
    }
}
