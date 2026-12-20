package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ContextAwareBase_getContext_2_STest {

    @Test
    public void testGetContext() {
        // Create an instance of the class under test
        ContextAwareBase base = new ContextAwareBase();

        // 1. Verify that the initial context is null
        assertNull("Context should be null before it is set", base.getContext());

        // 2. Set a mock Context and verify that getContext returns the same instance
        Context mockContext = Mockito.mock(Context.class);
        base.setContext(mockContext);
        assertSame("getContext should return the Context that was set", mockContext, base.getContext());
    }
}
