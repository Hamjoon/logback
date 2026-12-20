package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.spi.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link LayoutBase#setContext(Context)}.
 */
public class LayoutBase_setContext_1_STest {

    /**
     * Verifies that {@code setContext} stores the supplied {@link Context}
     * and that the same instance can be retrieved via {@code getContext()}.
     */
    @Test
    public void testSetContext() {
        // Arrange: create a mock Context and a concrete LayoutBase instance.
        Context mockContext = Mockito.mock(Context.class);
        LayoutBase<String> layout = new LayoutBase<String>() {
            @Override
            public String doLayout(String event) {
                // Simple stub implementation – not used in this test.
                return null;
            }
        };

        // Act: set the context on the layout.
        layout.setContext(mockContext);

        // Assert: the layout should return the exact same Context instance.
        assertSame("The context returned by getContext() should be the one set via setContext()", 
                   mockContext, layout.getContext());
    }
}
