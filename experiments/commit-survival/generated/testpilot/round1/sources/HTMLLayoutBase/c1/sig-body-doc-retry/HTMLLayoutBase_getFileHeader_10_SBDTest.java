package ch.qos.logback.core.html;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Collections;
import java.util.Map;

/**
 * Tests for {@link HTMLLayoutBase#getFileHeader()}.
 */
public class HTMLLayoutBase_getFileHeader_10_SBDTest {

    @Test
    public void testGetFileHeader() {
        // Create a minimal concrete subclass of the abstract HTMLLayoutBase.
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public String getPresentationHeader() {
                // Not used by getFileHeader(); return an empty string.
                return "";
            }

            @Override
            public String getPresentationFooter() {
                // Not used by getFileHeader(); return an empty string.
                return "";
            }

            @Override
            public Map<String, String> getDefaultConverterMap() {
                // No converters needed for this test.
                return Collections.emptyMap();
            }
        };

        // Use a deterministic title so we can assert on it.
        layout.setTitle("MyTitle");

        // Invoke the method under test.
        String header = layout.getFileHeader();

        // Expected line separator (platform‑independent).
        String ls = CoreConstants.LINE_SEPARATOR;

        // Build the expected beginning of the header string.
        String expectedStart = "<!DOCTYPE html PUBLIC \"-//W3C//DTD XHTML 1.0 Strict//EN\""
                + " \"http://www.w3.org/TR/xhtml1/DTD/xhtml1-strict.dtd\">" + ls
                + "<html>" + ls
                + "  <head>" + ls
                + "    <title>" + "MyTitle" + "</title>" + ls;

        // Verify that the header starts with the expected DOCTYPE, html, head and title.
        assertThat(header, Matchers.startsWith(expectedStart));

        // Verify that the closing </head> and opening <body> tags are present in the correct order.
        String expectedMiddle = ls + "  </head>" + ls + "<body>" + ls;
        assertThat(header, Matchers.containsString(expectedMiddle));

        // The method always terminates with a line separator.
        assertTrue("Header should end with a line separator", header.endsWith(ls));
    }
}
