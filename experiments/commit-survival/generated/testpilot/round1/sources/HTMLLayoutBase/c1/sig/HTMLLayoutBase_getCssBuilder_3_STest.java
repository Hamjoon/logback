package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.ConverterUtil;
import ch.qos.logback.core.pattern.parser.Node;
import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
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
        };

        // First call – should create a non‑null CssBuilder.
        HTMLLayoutBase.CssBuilder builder1 = layout.getCssBuilder();
        assertNotNull("CssBuilder should not be null on first call", builder1);

        // The default CSS added by HTMLLayoutBase must contain a known rule.
        String css = builder1.toString();
        assertThat("Default CSS should contain the border‑collapse rule",
                css, containsString("border-collapse: collapse"));

        // Second call – should return the same instance (cached).
        HTMLLayoutBase.CssBuilder builder2 = layout.getCssBuilder();
        assertSame("Subsequent calls should return the same CssBuilder instance",
                builder1, builder2);
    }
}
