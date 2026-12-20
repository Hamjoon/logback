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
 * Tests for {@link HTMLLayoutBase#getContentType()}.
 */
public class HTMLLayoutBase_getContentType_9_SDTest {

    @Test
    public void testGetContentType() {
        // HTMLLayoutBase is abstract, so we create a minimal concrete subclass.
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // Not needed for this test.
                return null;
            }
        };

        // The expected content type according to the Javadoc.
        String expected = "text/html";

        // Verify that getContentType returns the expected value.
        assertEquals("Content type should be text/html", expected, layout.getContentType());

        // Call it a second time to ensure the value is stable.
        assertEquals("Content type should remain constant across calls", expected, layout.getContentType());
    }
}
