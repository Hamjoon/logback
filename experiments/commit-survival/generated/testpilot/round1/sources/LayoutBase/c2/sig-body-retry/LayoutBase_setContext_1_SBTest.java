package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link LayoutBase#setContext(Context)}.
 */
public class LayoutBase_setContext_1_SBTest {

    /**
     * A minimal concrete implementation of {@link LayoutBase} required for testing.
     */
    private static class TestLayout extends LayoutBase<Object> {
        @Override
        public String doLayout(Object event) {
            // No actual layout logic needed for this test.
            return null;
        }
    }

    @Test
    public void testSetContext() {
        // Arrange: create a layout instance and a mock Context.
        TestLayout layout = new TestLayout();
        assertNull("Context should be null before setContext()", layout.getContext());

        ContextBase mockContext = Mockito.mock(ContextBase.class);

        // Act: set the mock context.
        layout.setContext(mockContext);

        // Assert: the layout should now return the same context instance.
        assertSame("Context should be the one that was set", mockContext, layout.getContext());
    }
}
