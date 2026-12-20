package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link LayoutBase#setContext(Context)}.
 */
public class LayoutBase_setContext_1_SBTest {

    @Test
    public void testSetContext() {
        // Arrange: create a mock ContextBase (which implements Context) and a concrete LayoutBase instance
        ContextBase mockContext = Mockito.mock(ContextBase.class);
        LayoutBase<String> layout = new LayoutBase<String>() {
            @Override
            public String doLayout(String event) {
                // No real layout needed for this test
                return null;
            }
        };

        // Pre‑condition: the context should be null
        assertNull("Context should be null before setContext()", layout.getContext());

        // Act: set a non‑null context
        layout.setContext(mockContext);

        // Assert: the layout now returns the same context instance
        assertSame("Layout should retain the context that was set", mockContext, layout.getContext());

        // Act: set the context to null
        layout.setContext(null);

        // Assert: the context is cleared
        assertNull("Context should be null after setting null", layout.getContext());
    }
}
