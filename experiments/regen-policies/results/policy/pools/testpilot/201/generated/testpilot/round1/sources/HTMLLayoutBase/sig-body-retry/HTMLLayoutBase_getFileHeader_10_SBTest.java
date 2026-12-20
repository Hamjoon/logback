package ch.qos.logback.core.html;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Collections;
import java.util.Map;

/**
 * Tests the {@link HTMLLayoutBase#getFileHeader()} implementation.
 */
public class HTMLLayoutBase_getFileHeader_10_SBTest {

    /**
     * Minimal concrete implementation of {@link HTMLLayoutBase} that satisfies the
     * abstract contract. The {@code getDefaultConverterMap()} method is not used by
     * {@code getFileHeader()}, so we can safely return an empty map.
     */
    private static class TestHTMLLayout extends HTMLLayoutBase<Object> {
        @Override
        protected Map getDefaultConverterMap() {
            return Collections.emptyMap();
        }
    }

    @Test
    public void testGetFileHeader() {
        // Create a concrete instance of the abstract HTMLLayoutBase using the test subclass.
        HTMLLayoutBase<Object> layout = new TestHTMLLayout();

        // Use a distinctive title so we can verify it appears in the output.
        String testTitle = "My Test Title";
        layout.setTitle(testTitle);

        // Invoke the method under test.
        String header = layout.getFileHeader();

        // Verify the header starts with the correct DOCTYPE declaration.
        String doctypeStart = "<!DOCTYPE html PUBLIC \"-//W3C//DTD XHTML 1.0 Strict//EN\""
                + " \"http://www.w3.org/TR/xhtml1/DTD/xhtml1-strict.dtd\">";
        assertTrue("Header should start with the DOCTYPE declaration",
                header.startsWith(doctypeStart));

        // Verify that the title we set appears inside the <title> element.
        assertThat("Header should contain the supplied title",
                header, Matchers.containsString("<title>" + testTitle + "</title>"));

        // Verify that the header contains the opening <body> tag followed by a line separator.
        String expectedBodyTag = "<body>" + CoreConstants.LINE_SEPARATOR;
        assertThat("Header should contain the opening <body> tag",
                header, Matchers.containsString(expectedBodyTag));

        // Verify that the header ends with the opening <body> tag (i.e., no closing </body> yet).
        assertTrue("Header should end with the opening <body> tag",
                header.endsWith(expectedBodyTag));
    }
}
