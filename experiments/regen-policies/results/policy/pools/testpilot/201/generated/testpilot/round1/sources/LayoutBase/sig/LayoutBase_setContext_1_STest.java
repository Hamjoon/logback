package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.spi.Context;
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

        // Mock a Context instance
        Context mockContext = Mockito.mock(Context.class);

        // Invoke the method under test
        layout.setContext(mockContext);

        // Verify that the context was stored correctly
        assertSame("The context set via setContext should be returned by getContext",
                mockContext, layout.getContext());

        // Additional sanity check: repeated calls return the same reference
        assertSame(layout.getContext(), layout.getContext());
    }
}
