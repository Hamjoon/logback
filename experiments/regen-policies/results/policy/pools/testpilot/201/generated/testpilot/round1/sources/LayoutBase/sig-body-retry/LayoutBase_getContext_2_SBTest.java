package ch.qos.logback.core;

import ch.qos.logback.core.Context;   // Fixed import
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
        LayoutBase<Object> layout = new LayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // No real layout logic needed for this test.
                return null;
            }
        };

        // Mock a Context instance.
        Context mockContext = Mockito.mock(Context.class);

        // Set the mocked context on the layout.
        layout.setContext(mockContext);

        // Verify that getContext returns the same instance that was set.
        assertSame(
                "LayoutBase#getContext() should return the context that was set via setContext()",
                mockContext,
                layout.getContext()
        );
    }
}
