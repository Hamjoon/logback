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
        // HTMLLayoutBase is abstract, so we create a minimal anonymous subclass.
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // Not relevant for this test.
                return "";
            }
        };

        // The contract states that the content type must be exactly "text/html".
        String contentType = layout.getContentType();

        // Basic assertions.
        assertNotNull("Content type should not be null", contentType);
        assertEquals("Content type should be 'text/html'", "text/html", contentType);

        // Using Hamcrest for an additional expressive check.
        assertThat(contentType, Matchers.equalToIgnoringCase("text/html"));
    }
}
