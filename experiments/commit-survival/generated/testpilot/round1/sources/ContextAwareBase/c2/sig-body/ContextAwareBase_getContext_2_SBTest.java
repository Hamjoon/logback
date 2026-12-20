package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ContextAwareBase#getContext()}.
 */
public class ContextAwareBase_getContext_2_SBTest {

    @Test
    public void testGetContext() {
        // Create an instance of the class under test.
        ContextAwareBase base = new ContextAwareBase();

        // By default the context should be null.
        assertNull("Context should be null before it is set", base.getContext());

        // Mock a Context and set it.
        Context mockContext = Mockito.mock(Context.class);
        base.setContext(mockContext);

        // The getter must return the same instance that was set.
        assertSame("Getter should return the context that was set", mockContext, base.getContext());

        // Reset the context to null and verify the getter reflects the change.
        base.setContext(null);
        assertNull("Context should be null after being cleared", base.getContext());
    }
}
