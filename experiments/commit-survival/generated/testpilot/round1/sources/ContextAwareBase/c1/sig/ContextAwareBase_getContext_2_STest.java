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

        // Mock a Context instance
        Context mockContext = Mockito.mock(Context.class);

        // Set the mock context
        base.setContext(mockContext);

        // Verify that getContext returns the same instance that was set
        assertSame("getContext should return the context that was set", mockContext, base.getContext());
    }
}
