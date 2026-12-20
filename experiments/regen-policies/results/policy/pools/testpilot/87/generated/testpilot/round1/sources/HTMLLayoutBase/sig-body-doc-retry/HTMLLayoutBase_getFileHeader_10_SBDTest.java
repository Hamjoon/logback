package ch.qos.logback.core.html;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link HTMLLayoutBase#getFileHeader()}.
 */
public class HTMLLayoutBase_getFileHeader_10_SBDTest {

    @Test
    public void testGetFileHeader() {
        // Create a minimal concrete subclass of HTMLLayoutBase.
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public String getPresentationHeader() {
                return "";
            }

            @Override
            public String getPresentationFooter() {
                return "";
            }

            @Override
            public Map<String, String> getDefaultConverterMap() {
                // Return an empty map – the test does not depend on any converters.
                return new HashMap<>();
            }
        };

        // Use a custom title to make the output deterministic.
        layout.setTitle("TestTitle");

        // Invoke the method under test.
        String header = layout.getFileHeader();

        // Verify that the header contains the expected DOCTYPE declaration.
        assertThat(header, Matchers.containsString(
                "<!DOCTYPE html PUBLIC \"-//W3C//DTD XHTML 1.0 Strict//EN\""));

        // Verify that the <html> and <head> tags are present.
        assertThat(header, Matchers.containsString("<html>"));
        assertThat(header, Matchers.containsString("<head>"));

        // Verify that the title we set appears correctly.
        assertThat(header, Matchers.containsString("<title>TestTitle</title>"));

        // Verify that the body start tag is present and ends with the proper line separator.
        String expectedBodySuffix = "<body>" + CoreConstants.LINE_SEPARATOR;
        assertThat(header, Matchers.endsWith(expectedBodySuffix));

        // Additional sanity checks.
        assertTrue("Header should start with DOCTYPE", header.startsWith("<!DOCTYPE html"));
        assertTrue("Header should contain closing head tag", header.contains("</head>"));
    }
}
