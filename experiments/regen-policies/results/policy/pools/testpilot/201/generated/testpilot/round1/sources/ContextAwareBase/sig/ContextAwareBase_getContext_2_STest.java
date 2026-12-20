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
        // Create the object under test
        ContextAwareBase base = new ContextAwareBase();

        // Initially the context should be null
        assertNull("Context should be null before it is set", base.getContext());

        // Set a mock Context and verify that getContext returns the same instance
        Context mockContext = Mockito.mock(Context.class);
        base.setContext(mockContext);
        assertSame("getContext should return the Context that was set", mockContext, base.getContext());

        // Reset the context to null and verify again
        base.setContext(null);
        assertNull("Context should be null after being reset to null", base.getContext());
    }
}
