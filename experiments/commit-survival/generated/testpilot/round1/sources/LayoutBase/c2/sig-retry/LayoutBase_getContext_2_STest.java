package ch.qos.logback.core;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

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

        // Use a real ContextBase instance (no need for a mock)
        ContextBase context = new ContextBase();

        // Set the context on the layout
        layout.setContext(context);

        // Verify that getContext returns the same instance that was set
        assertSame("getContext should return the context that was set", context, layout.getContext());
    }
}
