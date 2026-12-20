package ch.qos.logback.core.html;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class HTMLLayoutBase_getFileFooter_13_SBTest {

    @Test
    public void testGetFileFooter() {
        // Create a minimal concrete subclass of HTMLLayoutBase to be able to instantiate it.
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<Object>() {
            @Override
            public String getFileHeader() {
                return "";
            }

            @Override
            public String getPresentationHeader() {
                return "";
            }

            @Override
            public String getPresentationFooter() {
                return "";
            }

            @Override
            public String getHeader() {
                return "";
            }

            @Override
            public String getPattern() {
                return "";
            }
        };

        // Invoke the method under test.
        String footer = layout.getFileFooter();

        // Expected value: a line separator followed by the closing HTML tags.
        String expected = CoreConstants.LINE_SEPARATOR + "</body></html>";

        // Verify that the returned footer matches the expected string exactly.
        assertEquals("HTMLLayoutBase#getFileFooter should return a line separator followed by </body></html>",
                expected, footer);
    }
}
