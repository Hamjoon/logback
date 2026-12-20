package ch.qos.logback.core;

import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.spi.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class LayoutBase_getContext_2_STest {

    @Test
    public void testGetContext() {
        // Create an anonymous concrete subclass of the abstract LayoutBase
        LayoutBase<Object> layout = new LayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // No real layout logic needed for this test
                return null;
            }
        };

        // By default the context should be null
        assertNull("Context should be null before it is set", layout.getContext());

        // Mock a Context instance
        Context mockContext = Mockito.mock(Context.class);

        // Set the mocked context on the layout
        layout.setContext(mockContext);

        // Verify that getContext returns the same instance that was set
        assertSame("getContext should return the context that was set", mockContext, layout.getContext());
    }
}
