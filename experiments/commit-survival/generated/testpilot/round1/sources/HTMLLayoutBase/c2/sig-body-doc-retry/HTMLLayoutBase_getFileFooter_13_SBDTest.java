package ch.qos.logback.core.html;

import org.junit.Test;
import static org.junit.Assert.*;

public class HTMLLayoutBase_getFileFooter_13_SBDTest {

    @Test
    public void testGetFileFooter() {
        // Create a minimal concrete subclass of the abstract HTMLLayoutBase.
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public String getPresentationHeader() {
                // Not relevant for this test – return an empty string.
                return "";
            }

            @Override
            public String getPresentationFooter() {
                // Not relevant for this test – return an empty string.
                return "";
            }
        };

        // The method under test should return a line separator followed by the HTML closing tags.
        String expected = System.getProperty("line.separator") + "</body></html>";
        String actual = layout.getFileFooter();

        // Verify the exact string returned.
        assertEquals("File footer does not match the expected value.", expected, actual);

        // Additional sanity checks (optional but useful):
        // 1. It must start with the platform line separator.
        assertTrue("Footer should start with a line separator.", actual.startsWith(System.getProperty("line.separator")));

        // 2. It must end with the closing HTML tags.
        assertTrue("Footer should end with </body></html>", actual.endsWith("</body></html>"));
    }
}
