package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ContextAwareBase#getContext()}.
 */
public class ContextAwareBase_getContext_2_STest {

    @Test
    public void testGetContext() {
        // ContextAwareBase should return null when no context has been set
        ContextAwareBase base = new ContextAwareBase();
        assertNull("Context should be null before being set", base.getContext());

        // After setting a context, getContext must return the same instance
        Context mockContext = Mockito.mock(Context.class);
        base.setContext(mockContext);
        assertSame("Context returned by getContext() must be the one that was set",
                mockContext, base.getContext());
    }
}
