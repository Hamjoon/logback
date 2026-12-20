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
 * Unit test for {@link HTMLLayoutBase#getContentType()}.
 */
public class HTMLLayoutBase_getContentType_9_STest {

    @Test
    public void testGetContentType() {
        // HTMLLayoutBase is a concrete class; we can instantiate it directly.
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<>();

        // The method should never return null.
        String contentType = layout.getContentType();
        assertNotNull("Content type must not be null", contentType);

        // According to the Logback implementation the content type is exactly "text/html".
        assertEquals("Unexpected content type", "text/html", contentType);

        // Verify case‑insensitive match using Hamcrest for extra confidence.
        assertThat(contentType, Matchers.equalToIgnoringCase("text/html"));
    }
}
