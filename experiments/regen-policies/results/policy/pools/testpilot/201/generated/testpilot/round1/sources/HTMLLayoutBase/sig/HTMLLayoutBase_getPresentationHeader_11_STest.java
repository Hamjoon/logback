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
 * Tests for {@link HTMLLayoutBase#getPresentationHeader()}.
 */
public class HTMLLayoutBase_getPresentationHeader_11_STest {

    @Test
    public void testGetPresentationHeader() {
        // Create a concrete instance of HTMLLayoutBase (it is not abstract in the library,
        // but we guard against the possibility by using an anonymous subclass).
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {};

        // Set a custom title to verify that the title is correctly embedded in the header.
        String customTitle = "MyCustomLogTitle";
        layout.setTitle(customTitle);

        // Invoke the method under test.
        String header = layout.getPresentationHeader();

        // Basic sanity checks.
        assertNotNull("Header should not be null", header);
        assertFalse("Header should not be empty", header.isEmpty());

        // Verify that the header contains the expected HTML fragments.
        assertThat(header, Matchers.allOf(
                Matchers.containsString("<!DOCTYPE html"),
                Matchers.containsString("<html>"),
                Matchers.containsString("<head>"),
                Matchers.containsString("<title>" + customTitle + "</title>"),
                Matchers.containsString("<h2>" + customTitle + "</h2>"),
                Matchers.containsString("<body>"),
                Matchers.containsString("<table")
        ));

        // Ensure the header ends with the opening of the table (the layout adds rows later).
        assertTrue("Header should end with the opening <table> tag (or contain it before rows)",
                header.trim().contains("<table"));
    }
}
