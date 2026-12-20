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

/**
 * Unit test for {@link HTMLLayoutBase#getContentType()}.
 */
public class HTMLLayoutBase_getContentType_9_SBDTest {

    @Test
    public void testGetContentType() {
        // HTMLLayoutBase is a generic class; we can safely use Object as the type argument
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<>();

        // The contract of getContentType() is to return the MIME type for HTML output.
        String contentType = layout.getContentType();

        // Verify that the returned value matches the expected constant.
        assertEquals("text/html", contentType);

        // Additional sanity checks using Hamcrest matchers.
        assertThat(contentType, Matchers.notNullValue());
        assertThat(contentType, Matchers.equalToIgnoringCase("text/html"));
    }
}
