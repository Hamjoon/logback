package ch.qos.logback.core;

import ch.qos.logback.core.spi.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link LayoutBase#setContext(Context)}.
 */
public class LayoutBase_setContext_1_STest {

    @Test
    public void testSetContext() {
        // Arrange: create a mock Context
        Context mockContext = Mockito.mock(Context.class);

        // Create a concrete instance of the abstract LayoutBase class
        LayoutBase<String> layout = new LayoutBase<String>() {
            @Override
            public String doLayout(String event) {
                // No real layout needed for this test
                return null;
            }
        };

        // Act: set the context on the layout
        layout.setContext(mockContext);

        // Assert: the layout should return the same context instance
        assertSame("The context returned by getContext() should be the one that was set",
                mockContext, layout.getContext());

        // Additionally, verify that the internal ContextAwareBase flag is set (no exception means success)
        // No further interaction is required for this simple contract test.
    }
}
