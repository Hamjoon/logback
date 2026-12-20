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

import java.util.HashMap;
import java.util.Map;

/**
 * Test for {@link HTMLLayoutBase#getPresentationHeader()}.
 */
public class HTMLLayoutBase_getPresentationHeader_11_STest {

    @Test
    public void testGetPresentationHeader() {
        // Create a minimal concrete subclass of HTMLLayoutBase.
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public String doLayout(Object event) {
                // Not needed for this test.
                return "";
            }

            @Override
            protected Map<String, Converter<?>> getDefaultConverterMap() {
                // Return an empty map – the test does not depend on any converters.
                return new HashMap<>();
            }
        };

        // Set a custom title so we can verify it appears in the header.
        String customTitle = "MyCustomLogTitle";
        layout.setTitle(customTitle);

        // Invoke the method under test.
        String header = layout.getPresentationHeader();

        // Basic sanity checks.
        assertNotNull("Header must not be null", header);
        assertThat("Header should contain the HTML <html> tag", header,
                Matchers.containsString("<html>"));
        assertThat("Header should contain the HTML <head> tag", header,
                Matchers.containsString("<head>"));
        assertThat("Header should contain the HTML <body> tag", header,
                Matchers.containsString("<body>"));
        assertThat("Header should contain the custom title", header,
                Matchers.containsString("<title>" + customTitle + "</title>"));
        // The header should start with a DOCTYPE declaration (as per Logback's implementation).
        assertTrue("Header should start with a DOCTYPE declaration",
                header.trim().startsWith("<!DOCTYPE"));
    }
}
