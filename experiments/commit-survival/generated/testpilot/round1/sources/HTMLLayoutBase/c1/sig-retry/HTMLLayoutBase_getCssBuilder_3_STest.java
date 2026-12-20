package ch.qos.logback.core.html;

import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

/**
 * Tests for {@link HTMLLayoutBase#getCssBuilder()}.
 */
public class HTMLLayoutBase_getCssBuilder_3_STest {

    @Test
    public void testGetCssBuilder() {
        // Create a minimal concrete subclass of HTMLLayoutBase.
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // Not needed for this test.
                return null;
            }

            @Override
            public Map<String, Converter<?>> getDefaultConverterMap() {
                // Provide an empty converter map – sufficient for this test.
                return Collections.emptyMap();
            }
        };

        // First call – should create a non‑null CssBuilder.
        Object builder1 = layout.getCssBuilder();
        assertNotNull("CssBuilder should not be null on first call", builder1);

        // The default CSS added by HTMLLayoutBase must contain a known rule.
        String css = builder1.toString();
        assertThat("Default CSS should contain the border‑collapse rule",
                css, containsString("border-collapse: collapse"));

        // Second call – should return the same instance (cached).
        Object builder2 = layout.getCssBuilder();
        assertSame("Subsequent calls should return the same CssBuilder instance",
                builder1, builder2);
    }
}
