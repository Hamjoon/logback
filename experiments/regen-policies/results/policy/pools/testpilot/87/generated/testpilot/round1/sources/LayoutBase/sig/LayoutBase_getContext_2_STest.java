// Use this package and copy the imports your test needs.
package ch.qos.logback.core;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class LayoutBase_getContext_2_STest {

    @Test
    public void testGetContext() {
        // Create a concrete instance of the abstract LayoutBase class
        LayoutBase<String> layout = new LayoutBase<String>() {
            @Override
            public String doLayout(String event) {
                // No real layout logic needed for this test
                return null;
            }
        };

        // 1. By default the context should be null
        assertNull("Context should be null before it is set", layout.getContext());

        // 2. Set a new Context and verify that getContext returns the same instance
        ContextBase ctx = new ContextBase();
        layout.setContext(ctx);
        assertSame("getContext should return the Context that was set", ctx, layout.getContext());
    }
}
