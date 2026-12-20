package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link LayoutBase#setContext(ContextBase)}.
 */
public class LayoutBase_setContext_1_STest {

    @Test
    public void testSetContext() {
        // Arrange: create a concrete Context instance
        ContextBase context = new ContextBase();

        // Create a concrete instance of the abstract LayoutBase class
        LayoutBase<String> layout = new LayoutBase<String>() {
            @Override
            public String doLayout(String event) {
                // No real layout needed for this test
                return null;
            }
        };

        // Act: set the context on the layout
        layout.setContext(context);

        // Assert: the layout should return the same context instance
        assertSame(
                "The context returned by getContext() should be the one that was set",
                context,
                layout.getContext()
        );

        // No further interaction is required for this simple contract test.
    }
}
