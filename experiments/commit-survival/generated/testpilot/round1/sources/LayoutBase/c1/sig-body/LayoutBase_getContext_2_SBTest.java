package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link LayoutBase#getContext()}.
 */
public class LayoutBase_getContext_2_SBTest {

    @Test
    public void testGetContext() {
        // Create a concrete instance of the abstract LayoutBase class.
        LayoutBase<String> layout = new LayoutBase<String>() {
            @Override
            public String doLayout(String event) {
                // No real layout logic needed for this test.
                return null;
            }
        };

        // By default the context should be null.
        assertNull("Context should be null before it is set", layout.getContext());

        // Mock a Context instance.
        Context mockContext = Mockito.mock(Context.class);

        // Set the mocked context.
        layout.setContext(mockContext);

        // Verify that getContext returns the same instance that was set.
        assertSame("getContext should return the context that was set", mockContext, layout.getContext());
    }
}
