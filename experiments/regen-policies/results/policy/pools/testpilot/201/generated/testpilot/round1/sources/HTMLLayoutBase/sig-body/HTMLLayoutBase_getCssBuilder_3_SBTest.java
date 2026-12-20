package ch.qos.logback.core.html;

import ch.qos.logback.core.html.HTMLLayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link HTMLLayoutBase#getCssBuilder()}.
 */
public class HTMLLayoutBase_getCssBuilder_3_SBTest {

    @Test
    public void testGetCssBuilder() {
        // Create a minimal concrete subclass of the abstract HTMLLayoutBase
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // Not needed for this test
                return null;
            }
        };

        // First retrieval – should be non‑null
        HTMLLayoutBase.CssBuilder builder1 = layout.getCssBuilder();
        assertNotNull("CssBuilder should not be null on first call", builder1);

        // Second retrieval – must be the same instance
        HTMLLayoutBase.CssBuilder builder2 = layout.getCssBuilder();
        assertSame("CssBuilder should be the same instance on subsequent calls", builder1, builder2);

        // Mutate the builder and verify the change is visible through the same instance
        builder1.addCss("body", "background:#fff;");
        String css = builder2.build();

        assertThat("Generated CSS should contain the selector added", css, Matchers.containsString("body"));
        assertThat("Generated CSS should contain the style added", css, Matchers.containsString("background:#fff;"));
    }
}
