package ch.qos.logback.core.html;

import ch.qos.logback.core.html.HTMLLayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Collections;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Tests for {@link HTMLLayoutBase#getCssBuilder()}.
 */
public class HTMLLayoutBase_getCssBuilder_3_SBTest {

    /**
     * Minimal concrete implementation of {@link HTMLLayoutBase} that
     * supplies the required abstract methods and exposes the protected
     * {@code CssBuilder} via a public accessor.
     */
    private static class TestLayout extends HTMLLayoutBase<Object> {

        @Override
        public String doLayout(Object event) {
            // Not needed for this test
            return null;
        }

        @Override
        protected Map<String, Supplier<Converter<Object>>> getDefaultConverterSupplierMap() {
            // The HTML layout does not need any converters for this test.
            return Collections.emptyMap();
        }

        /** Expose the protected {@code CssBuilder} for testing purposes. */
        public CssBuilder getBuilder() {
            return super.getCssBuilder();
        }
    }

    @Test
    public void testGetCssBuilder() {
        // Create the concrete layout instance
        TestLayout layout = new TestLayout();

        // First retrieval – should be non‑null
        HTMLLayoutBase.CssBuilder builder1 = layout.getBuilder();
        assertNotNull("CssBuilder should not be null on first call", builder1);

        // Second retrieval – must be the same instance
        HTMLLayoutBase.CssBuilder builder2 = layout.getBuilder();
        assertSame("CssBuilder should be the same instance on subsequent calls", builder1, builder2);

        // Mutate the builder and verify the change is visible through the same instance
        builder1.addCss("body", "background:#fff;");
        String css = builder2.build();

        assertThat("Generated CSS should contain the selector added", css,
                Matchers.containsString("body"));
        assertThat("Generated CSS should contain the style added", css,
                Matchers.containsString("background:#fff;"));
    }
}
