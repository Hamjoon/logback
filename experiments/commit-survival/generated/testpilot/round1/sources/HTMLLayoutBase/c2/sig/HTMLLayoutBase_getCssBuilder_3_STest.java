package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.ConverterUtil;
import ch.qos.logback.core.pattern.parser.Node;
import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.classic.spi.ILoggingEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link HTMLLayoutBase#getCssBuilder()}.
 */
public class HTMLLayoutBase_getCssBuilder_3_STest {

    /**
     * Verifies that {@code getCssBuilder()} returns a non‑null builder,
     * that the same instance is returned on subsequent calls, and that the
     * default CSS produced contains an expected fragment.
     */
    @Test
    public void testGetCssBuilder() {
        // Create a minimal concrete HTMLLayoutBase instance.
        HTMLLayoutBase<ILoggingEvent> layout = new HTMLLayoutBase<ILoggingEvent>() {
            @Override
            public String getPattern() {
                // Simple pattern – the actual value is irrelevant for this test.
                return "%msg";
            }
        };

        // First invocation must create a builder.
        HTMLLayoutBase.CssBuilder builder1 = layout.getCssBuilder();
        assertNotNull("First call to getCssBuilder() should not return null", builder1);

        // Subsequent invocation must return the same instance (cached).
        HTMLLayoutBase.CssBuilder builder2 = layout.getCssBuilder();
        assertSame("Subsequent calls should return the same CssBuilder instance", builder1, builder2);

        // The default CSS should contain a known fragment (e.g., a table style).
        String css = builder1.toString();
        assertThat("Default CSS should contain a table style definition",
                css, Matchers.containsString("table"));
    }
}
