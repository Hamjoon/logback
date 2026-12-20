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
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link HTMLLayoutBase#setCssBuilder(CssBuilder)}.
 */
public class HTMLLayoutBase_setCssBuilder_4_SBTest {

    /**
     * Simple concrete implementation of {@link HTMLLayoutBase} so that we can
     * instantiate it. The {@code doLayout} method is irrelevant for this test.
     * We also provide a minimal implementation of the abstract
     * {@code getDefaultConverterMap()} method.
     */
    private static class TestHTMLLayout extends HTMLLayoutBase<Object> {
        @Override
        public String doLayout(Object event) {
            return "";
        }

        @Override
        protected Map<String, String> getDefaultConverterMap() {
            // Return an empty map – the actual content is not needed for this test.
            return new HashMap<>();
        }
    }

    @Test
    public void testSetCssBuilder() {
        // Arrange: create layout and a CssBuilder mock
        TestHTMLLayout layout = new TestHTMLLayout();
        CssBuilder cssBuilder = Mockito.mock(CssBuilder.class);

        // Pre‑condition: the cssBuilder field should be null before we set it
        assertNull("cssBuilder should be null before setCssBuilder()", layout.cssBuilder);

        // Act: set the cssBuilder
        layout.setCssBuilder(cssBuilder);

        // Assert: the internal field must reference the same instance we passed
        assertSame(
                "cssBuilder field should reference the instance supplied to setCssBuilder",
                cssBuilder,
                layout.cssBuilder);
    }
}
