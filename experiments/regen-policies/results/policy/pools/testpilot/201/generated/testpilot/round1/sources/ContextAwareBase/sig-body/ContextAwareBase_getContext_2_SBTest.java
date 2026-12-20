package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ContextAwareBase_getContext_2_SBTest {

    @Test
    public void testGetContext() {
        // Create a fresh instance of ContextAwareBase
        ContextAwareBase base = new ContextAwareBase();

        // Initially the context should be null
        assertNull("Context should be null before it is set", base.getContext());

        // Mock a Context and set it on the base instance
        Context mockContext = Mockito.mock(Context.class);
        base.setContext(mockContext);

        // After setting, getContext should return the same instance
        assertSame("getContext should return the Context that was set", mockContext, base.getContext());
    }
}
