package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ContextAwareBase_getContext_2_SBTest {

    @Test
    public void testGetContext() {
        // Create an instance of the class under test
        ContextAwareBase base = new ContextAwareBase();

        // By default the context should be null
        assertNull("Context should be null before it is set", base.getContext());

        // Create a mock Context and set it
        Context mockContext = Mockito.mock(Context.class);
        base.setContext(mockContext);

        // Verify that getContext returns the same instance that was set
        assertSame("getContext should return the Context that was set", mockContext, base.getContext());
    }
}
