package ch.qos.logback.core;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class LayoutBase_setContext_1_STest {

    @Test
    public void testSetContext() {
        // Create a concrete instance of the abstract LayoutBase class
        LayoutBase<Object> layout = new LayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // No actual layout logic needed for this test
                return null;
            }
        };

        // Mock a ContextBase instance (ContextBase implements the missing Context interface)
        ContextBase mockContext = Mockito.mock(ContextBase.class);

        // Invoke the method under test
        layout.setContext(mockContext);

        // Verify that the context was stored correctly
        assertSame("The context set via setContext should be returned by getContext",
                mockContext, layout.getContext());

        // Additional sanity check: repeated calls return the same reference
        assertSame(layout.getContext(), layout.getContext());
    }
}
