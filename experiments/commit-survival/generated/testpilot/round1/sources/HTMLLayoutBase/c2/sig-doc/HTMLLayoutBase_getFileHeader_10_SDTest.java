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
 * Tests for {@link HTMLLayoutBase#getFileHeader()}.
 */
public class HTMLLayoutBase_getFileHeader_10_SDTest {

    @Test
    public void testGetFileHeader() {
        // Create an anonymous concrete instance of the generic HTMLLayoutBase.
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {};

        // Verify the default header contains the default title.
        String defaultHeader = layout.getFileHeader();
        assertNotNull("Header must not be null", defaultHeader);
        assertThat("Default header should contain the default title",
                defaultHeader, Matchers.containsString("<title>" + layout.getTitle() + "</title>"));

        // Set a custom title and CSS and verify they appear in the generated header.
        layout.setTitle("Custom Log Title");
        layout.setCss("body { background:#f0f0f0; }");

        String customHeader = layout.getFileHeader();
        assertNotNull("Custom header must not be null", customHeader);
        assertThat("Custom header should contain the custom title",
                customHeader, Matchers.containsString("<title>Custom Log Title</title>"));
        assertThat("Custom header should contain the custom CSS",
                customHeader, Matchers.containsString("body { background:#f0f0f0; }"));
    }
}
