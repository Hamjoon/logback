package ch.qos.logback.core;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link LayoutBase#getContext()}.
 */
public class LayoutBase_getContext_2_SBTest {

    @Test
    public void testGetContext() {
        // Create a concrete instance of the abstract LayoutBase class.
        LayoutBase<String> layout = new LayoutBase<String>() {
            @Override
            public String doLayout(String event) {
                // No real layout logic needed for this test.
                return null;
            }
        };

        // Initially the context should be null.
        assertNull("Context should be null before it is set", layout.getContext());

        // Use a real Context implementation and assign it to the layout.
        ContextBase context = new ContextBase();
        layout.setContext(context);

        // Verify that getContext returns the same instance that was set.
        assertSame("getContext should return the Context that was set", context, layout.getContext());
    }
}
