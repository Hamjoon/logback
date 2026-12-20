package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.ConverterUtil;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.pattern.parser.Node;
import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link HTMLLayoutBase#setCssBuilder(CssBuilder)}.
 */
public class HTMLLayoutBase_setCssBuilder_4_SBTest {

    /**
     * Simple concrete subclass of {@link HTMLLayoutBase} that exposes the
     * protected {@code cssBuilder} field via a getter.
     */
    private static class TestHTMLLayout extends HTMLLayoutBase<Object> {
        @Override
        public String doLayout(Object event) {
            // Not needed for this test.
            return null;
        }

        CssBuilder getCssBuilder() {
            return this.cssBuilder;
        }
    }

    @Test
    public void testSetCssBuilder() {
        // Arrange: create layout and a mock CssBuilder.
        TestHTMLLayout layout = new TestHTMLLayout();
        assertNull("cssBuilder should be null before setting", layout.getCssBuilder());

        CssBuilder mockBuilder = Mockito.mock(CssBuilder.class);

        // Act: set the CssBuilder.
        layout.setCssBuilder(mockBuilder);

        // Assert: the internal field now references the mock instance.
        assertSame("cssBuilder should be the instance that was set", mockBuilder, layout.getCssBuilder());
    }
}
