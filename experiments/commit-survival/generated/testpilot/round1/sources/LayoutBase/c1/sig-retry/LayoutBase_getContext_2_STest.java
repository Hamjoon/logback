package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class LayoutBase_getContext_2_STest {

    @Test
    public void testGetContext() {
        // Create a concrete LayoutBase instance via an anonymous subclass
        LayoutBase<Object> layout = new LayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                return "";
            }
        };

        // Before any context is set, getContext() should return null
        assertNull("Context should be null before being set", layout.getContext());

        // Mock a ContextBase instance (ContextBase implements the Context interface)
        ContextBase mockContext = Mockito.mock(ContextBase.class);

        // Set the mocked context on the layout
        layout.setContext(mockContext);

        // Retrieve the context and verify it is the same instance that was set
        assertSame("Retrieved context should be the same instance that was set",
                mockContext, layout.getContext());
        assertThat(layout.getContext(), Matchers.sameInstance(mockContext));
    }
}
