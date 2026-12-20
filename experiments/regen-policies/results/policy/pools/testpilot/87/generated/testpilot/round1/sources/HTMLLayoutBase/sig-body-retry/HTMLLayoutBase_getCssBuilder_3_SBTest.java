package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.Map;

/**
 * Tests the {@link HTMLLayoutBase#getCssBuilder()} method.
 */
public class HTMLLayoutBase_getCssBuilder_3_SBTest {

    @Test
    public void testGetCssBuilder() {
        // Create a minimal concrete subclass of HTMLLayoutBase.
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // No actual layout needed for this test.
                return "";
            }

            @Override
            protected Map<String, String> getDefaultConverterMap() {
                // HTMLLayoutBase is abstract and requires this method.
                // For the purpose of this test an empty map is sufficient.
                return Collections.emptyMap();
            }
        };

        // Provide a (mocked) Context – required for start().
        Context mockContext = Mockito.mock(Context.class);
        layout.setContext(mockContext);

        // Initialise the layout; this creates the internal CssBuilder.
        layout.start();

        // First retrieval – should be non‑null.
        Object builder1 = layout.getCssBuilder();
        assertNotNull("CssBuilder should be instantiated after start()", builder1);

        // Second retrieval – must be the same instance.
        Object builder2 = layout.getCssBuilder();
        assertSame("Subsequent calls to getCssBuilder() must return the same object",
                builder1, builder2);
    }
}
