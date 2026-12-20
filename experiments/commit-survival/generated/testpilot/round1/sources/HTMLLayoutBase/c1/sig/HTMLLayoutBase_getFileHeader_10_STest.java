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
 * Test for {@link HTMLLayoutBase#getFileHeader()}.
 */
public class HTMLLayoutBase_getFileHeader_10_STest {

    @Test
    public void testGetFileHeader() {
        // HTMLLayoutBase is not abstract in the current Logback version,
        // but to be safe we create an anonymous subclass.
        HTMLLayoutBase layout = new HTMLLayoutBase() {
            // No additional behaviour required for this test.
        };

        // Set a custom title to verify that the title is correctly inserted.
        String customTitle = "My Test Title";
        layout.setTitle(customTitle);

        // Invoke the method under test.
        String header = layout.getFileHeader();

        // Basic sanity checks.
        assertNotNull("Header should not be null", header);
        assertFalse("Header should not be empty", header.isEmpty());

        // Verify that the header starts with the expected DOCTYPE declaration.
        assertThat(header, Matchers.startsWith("<!DOCTYPE html"));

        // Verify that the custom title appears inside the <title> element.
        assertThat(header, Matchers.containsString("<title>" + customTitle + "</title>"));

        // Verify that the charset meta tag uses the default charset (UTF-8).
        String expectedMeta = "<meta http-equiv=\"Content-Type\" content=\"text/html; charset=" + CoreConstants.UTF_8 + "\">";
        assertThat(header, Matchers.containsString(expectedMeta));

        // Verify that a table element is opened (the layout always creates a table for log entries).
        assertThat(header, Matchers.containsString("<table"));
        assertThat(header, Matchers.containsString("<tr>"));
    }
}
